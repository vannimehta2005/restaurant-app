package com.restaurant.restaurantmanagement.Service;

import com.restaurant.restaurantmanagement.DTO.order.AddOrderItemDto;
import com.restaurant.restaurantmanagement.DTO.order.OrderItemResponseDto;
import com.restaurant.restaurantmanagement.DTO.order.UpdateOrderItemDto;
import com.restaurant.restaurantmanagement.DTO.order.VoidOrderItemDto;
import com.restaurant.restaurantmanagement.Exceptions.BadRequestException;
import com.restaurant.restaurantmanagement.Exceptions.ConflictException;
import com.restaurant.restaurantmanagement.Exceptions.NotFoundException;
import com.restaurant.restaurantmanagement.Mapper.DtoMapper;
import com.restaurant.restaurantmanagement.Model.MenuItem;
import com.restaurant.restaurantmanagement.Model.Order;
import com.restaurant.restaurantmanagement.Model.OrderItem;
import com.restaurant.restaurantmanagement.Repo.IMenuItemRepo;
import com.restaurant.restaurantmanagement.Repo.IOrderItemRepo;
import com.restaurant.restaurantmanagement.Repo.IOrderRepo;
import com.restaurant.restaurantmanagement.Security.AuthUser;
import com.restaurant.restaurantmanagement.Util.AppConstants.EventType;
import com.restaurant.restaurantmanagement.Util.AppConstants.ItemStatus;
import com.restaurant.restaurantmanagement.Util.AppConstants.OrderStatus;
import com.restaurant.restaurantmanagement.Util.TextUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

/**
 * Items inside an order. Items are never deleted: a removed item becomes VOIDED
 * (with a reason and time, and the user who did it is stored in the order history).
 *
 * The order total is recalculated from the ACTIVE items every time an item changes.
 */
@Service
public class OrderItemService {

    // Items can be added or voided until the food is READY.
    private static final Set<String> ADD_OR_VOID_STATUSES =
            Set.of(OrderStatus.PLACED, OrderStatus.ACCEPTED, OrderStatus.PREPARING);

    // Quantity / instructions can only be edited before the chef starts preparing.
    private static final Set<String> EDIT_STATUSES = Set.of(OrderStatus.PLACED, OrderStatus.ACCEPTED);

    private final IOrderItemRepo itemRepo;
    private final IOrderRepo orderRepo;
    private final IMenuItemRepo menuItemRepo;
    private final OrderAccessService accessService;
    private final OrderEventService eventService;

    public OrderItemService(IOrderItemRepo itemRepo, IOrderRepo orderRepo, IMenuItemRepo menuItemRepo,
                            OrderAccessService accessService, OrderEventService eventService) {
        this.itemRepo = itemRepo;
        this.orderRepo = orderRepo;
        this.menuItemRepo = menuItemRepo;
        this.accessService = accessService;
        this.eventService = eventService;
    }

    @Transactional
    public OrderItemResponseDto addItem(Long orderId, AddOrderItemDto dto, AuthUser user) {
        Order order = accessService.getOrderForUpdate(orderId);
        accessService.requireWaiterWithAccess(order, user);
        requireStatus(order, ADD_OR_VOID_STATUSES, "add items to");

        MenuItem menuItem = menuItemRepo.findById(dto.menuItemId)
                .orElseThrow(() -> new NotFoundException("Menu item not found with id " + dto.menuItemId));
        assertOrderable(menuItem);

        OrderItem item = itemRepo.save(buildItem(order, menuItem, dto.quantity, dto.specialInstructions));
        recalculateTotal(order);

        eventService.record(order, user.userId(), EventType.ITEM_ADDED, null, describe(item),
                "Added " + describe(item));
        return DtoMapper.toOrderItemDto(item);
    }

    @Transactional(readOnly = true)
    public List<OrderItemResponseDto> listItems(Long orderId, AuthUser user) {
        Order order = accessService.getOrder(orderId);
        accessService.requireCanView(order, user);
        return itemRepo.findByOrder_OrderIdOrderByAddedAtAsc(orderId).stream()
                .map(DtoMapper::toOrderItemDto)
                .toList();
    }

    @Transactional
    public OrderItemResponseDto updateItem(Long orderId, Long itemId, UpdateOrderItemDto dto, AuthUser user) {
        if (dto.quantity == null && dto.specialInstructions == null) {
            throw new BadRequestException("Send quantity and/or specialInstructions to update");
        }
        Order order = accessService.getOrderForUpdate(orderId);
        accessService.requireWaiterWithAccess(order, user);
        requireStatus(order, EDIT_STATUSES, "edit items of");

        OrderItem item = findItem(orderId, itemId);
        requireActive(item);
        String before = describe(item);

        if (dto.quantity != null) {
            item.quantity = dto.quantity;
            item.itemTotal = lineTotal(item.unitPrice, dto.quantity);
        }
        if (dto.specialInstructions != null) {
            item.specialInstructions = TextUtil.clean(dto.specialInstructions);
        }
        itemRepo.save(item);
        recalculateTotal(order);

        eventService.record(order, user.userId(), EventType.ITEM_UPDATED, before, describe(item),
                "Updated item " + item.itemNameSnapshot);
        return DtoMapper.toOrderItemDto(item);
    }

    @Transactional
    public OrderItemResponseDto voidItem(Long orderId, Long itemId, VoidOrderItemDto dto, AuthUser user) {
        Order order = accessService.getOrderForUpdate(orderId);
        accessService.requireWaiterWithAccess(order, user);
        requireStatus(order, ADD_OR_VOID_STATUSES, "void items of");

        OrderItem item = findItem(orderId, itemId);
        requireActive(item);
        if (itemRepo.countByOrder_OrderIdAndItemStatus(orderId, ItemStatus.ACTIVE) <= 1) {
            throw new BadRequestException(
                    "An order must keep at least one active item. Cancel the order instead (only possible "
                            + "before preparation starts).");
        }

        item.itemStatus = ItemStatus.VOIDED;
        item.voidReason = dto.reason.trim();
        item.voidedAt = LocalDateTime.now();
        itemRepo.save(item);
        recalculateTotal(order);

        eventService.record(order, user.userId(), EventType.ITEM_VOIDED, describe(item), ItemStatus.VOIDED,
                "Voided " + describe(item) + ". Reason: " + item.voidReason);
        return DtoMapper.toOrderItemDto(item);
    }

    // ---------- helpers also used by OrderService ----------

    /** A menu item can be ordered only if it is available and its category is active. */
    public void assertOrderable(MenuItem menuItem) {
        boolean orderable = Boolean.TRUE.equals(menuItem.isAvailable)
                && Boolean.TRUE.equals(menuItem.category.isActive);
        if (!orderable) {
            throw new ConflictException("'" + menuItem.itemName + "' is currently not available");
        }
    }

    /**
     * Builds a new order line. The name and price are COPIED from the menu now (snapshot),
     * so later menu changes never change old orders. The price never comes from the frontend.
     */
    public OrderItem buildItem(Order order, MenuItem menuItem, Integer quantity, String specialInstructions) {
        OrderItem item = new OrderItem();
        item.order = order;
        item.menuItem = menuItem;
        item.itemNameSnapshot = menuItem.itemName;
        item.quantity = quantity;
        item.unitPrice = menuItem.price;
        item.itemTotal = lineTotal(menuItem.price, quantity);
        item.specialInstructions = TextUtil.clean(specialInstructions);
        item.itemStatus = ItemStatus.ACTIVE;
        item.addedAt = LocalDateTime.now();
        return item;
    }

    /** Order total = sum of the ACTIVE items' totals. Voided items are ignored. */
    public void recalculateTotal(Order order) {
        BigDecimal total = itemRepo.findByOrder_OrderIdAndItemStatus(order.orderId, ItemStatus.ACTIVE).stream()
                .map(item -> item.itemTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
        order.totalAmount = total;
        orderRepo.save(order);
    }

    // ---------- private helpers ----------

    private BigDecimal lineTotal(BigDecimal unitPrice, int quantity) {
        return unitPrice.multiply(BigDecimal.valueOf(quantity)).setScale(2, RoundingMode.HALF_UP);
    }

    private OrderItem findItem(Long orderId, Long itemId) {
        return itemRepo.findByOrderItemIdAndOrder_OrderId(itemId, orderId)
                .orElseThrow(() -> new NotFoundException("Item " + itemId + " not found in order " + orderId));
    }

    private void requireActive(OrderItem item) {
        if (!ItemStatus.ACTIVE.equals(item.itemStatus)) {
            throw new ConflictException("This item has already been voided");
        }
    }

    private void requireStatus(Order order, Set<String> allowed, String action) {
        if (!allowed.contains(order.orderStatus)) {
            throw new ConflictException("Cannot " + action + " an order that is " + order.orderStatus);
        }
    }

    /** Example: "2 x Paneer Tikka (Less spicy, no onions)" */
    private String describe(OrderItem item) {
        String text = item.quantity + " x " + item.itemNameSnapshot;
        if (item.specialInstructions != null) {
            text += " (" + item.specialInstructions + ")";
        }
        return text;
    }
}
