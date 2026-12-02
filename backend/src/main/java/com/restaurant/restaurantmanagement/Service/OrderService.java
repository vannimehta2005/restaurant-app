package com.restaurant.restaurantmanagement.Service;

import com.restaurant.restaurantmanagement.DTO.order.*;
import com.restaurant.restaurantmanagement.Exceptions.BadRequestException;
import com.restaurant.restaurantmanagement.Exceptions.ConflictException;
import com.restaurant.restaurantmanagement.Exceptions.ForbiddenException;
import com.restaurant.restaurantmanagement.Exceptions.NotFoundException;
import com.restaurant.restaurantmanagement.Mapper.DtoMapper;
import com.restaurant.restaurantmanagement.Model.*;
import com.restaurant.restaurantmanagement.Repo.*;
import com.restaurant.restaurantmanagement.Security.AuthUser;
import com.restaurant.restaurantmanagement.Util.AppConstants.*;
import com.restaurant.restaurantmanagement.Util.TextUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Order life cycle:  PLACED -> ACCEPTED -> PREPARING -> READY -> SERVED   (CANCELLED is a dead end)
 *
 *  - waiter creates the order (PLACED, no chef yet)
 *  - a chef accepts it (ACCEPTED, that chef is now assigned)
 *  - the assigned chef moves it to PREPARING, then READY
 *  - a waiter with access marks it SERVED
 *  - it can be cancelled only while PLACED or ACCEPTED (before preparation starts)
 *
 * Every change also writes a line to the order history.
 */
@Service
public class OrderService {

    private static final Set<String> ALL_ORDER_STATUSES = Set.of(OrderStatus.PLACED, OrderStatus.ACCEPTED,
            OrderStatus.PREPARING, OrderStatus.READY, OrderStatus.SERVED, OrderStatus.CANCELLED);

    private final IOrderRepo orderRepo;
    private final IDiningTableRepo tableRepo;
    private final IMenuItemRepo menuItemRepo;
    private final IOrderItemRepo itemRepo;
    private final IPaymentRepo paymentRepo;
    private final IOrderCollaboratorRepo collaboratorRepo;
    private final IUserRepo userRepo;
    private final OrderItemService orderItemService;
    private final OrderEventService eventService;
    private final OrderAccessService accessService;
    private final DiningTableService tableService;

    public OrderService(IOrderRepo orderRepo, IDiningTableRepo tableRepo, IMenuItemRepo menuItemRepo,
                        IOrderItemRepo itemRepo, IPaymentRepo paymentRepo, IOrderCollaboratorRepo collaboratorRepo,
                        IUserRepo userRepo, OrderItemService orderItemService, OrderEventService eventService,
                        OrderAccessService accessService, DiningTableService tableService) {
        this.orderRepo = orderRepo;
        this.tableRepo = tableRepo;
        this.menuItemRepo = menuItemRepo;
        this.itemRepo = itemRepo;
        this.paymentRepo = paymentRepo;
        this.collaboratorRepo = collaboratorRepo;
        this.userRepo = userRepo;
        this.orderItemService = orderItemService;
        this.eventService = eventService;
        this.accessService = accessService;
        this.tableService = tableService;
    }

    // ------------------------------------------------------------------
    // Create
    // ------------------------------------------------------------------

    @Transactional
    public OrderResponseDto createOrder(CreateOrderDto dto, AuthUser user) {
        // Lock the table row so two waiters cannot take the same table at the same moment.
        DiningTable table = tableRepo.findWithLockByTableId(dto.tableId)
                .orElseThrow(() -> new NotFoundException("Dining table not found with id " + dto.tableId));
        if (!TableStatus.AVAILABLE.equals(table.tableStatus)) {
            throw new ConflictException("Table " + table.tableNumber + " is not available (current status: "
                    + table.tableStatus + ")");
        }

        // Load every menu item once and check that each one can be ordered.
        Set<Long> menuItemIds = dto.items.stream().map(line -> line.menuItemId).collect(Collectors.toSet());
        Map<Long, MenuItem> menuItems = menuItemRepo.findAllById(menuItemIds).stream()
                .collect(Collectors.toMap(menuItem -> menuItem.itemId, menuItem -> menuItem));
        for (AddOrderItemDto line : dto.items) {
            MenuItem menuItem = menuItems.get(line.menuItemId);
            if (menuItem == null) {
                throw new NotFoundException("Menu item not found with id " + line.menuItemId);
            }
            orderItemService.assertOrderable(menuItem);
        }

        User createdBy = userRepo.findById(user.userId())
                .orElseThrow(() -> new NotFoundException("User not found"));

        Order order = new Order();
        // The real number needs the generated id, so use a unique placeholder first.
        order.orderNumber = "PENDING-" + UUID.randomUUID();
        order.diningTable = table;
        order.createdBy = createdBy;
        order.assignedChef = null;
        order.orderStatus = OrderStatus.PLACED;
        order.paymentStatus = PaymentStatus.UNPAID;
        order.totalAmount = BigDecimal.ZERO;
        order.notes = TextUtil.clean(dto.notes);
        order.placedAt = LocalDateTime.now();
        order = orderRepo.saveAndFlush(order);
        order.orderNumber = "ORD-" + order.placedAt.format(DateTimeFormatter.ofPattern("yyyyMMdd"))
                + "-" + String.format("%05d", order.orderId);

        for (AddOrderItemDto line : dto.items) {
            MenuItem menuItem = menuItems.get(line.menuItemId);
            itemRepo.save(orderItemService.buildItem(order, menuItem, line.quantity, line.specialInstructions));
        }
        orderItemService.recalculateTotal(order);

        table.tableStatus = TableStatus.OCCUPIED;
        tableRepo.save(table);

        eventService.record(order, user.userId(), EventType.ORDER_CREATED, null, OrderStatus.PLACED,
                "Order " + order.orderNumber + " placed for table " + table.tableNumber
                        + " with " + dto.items.size() + " item line(s)");

        return buildOrderResponse(order, user);
    }

    // ------------------------------------------------------------------
    // Read
    // ------------------------------------------------------------------

    @Transactional(readOnly = true)
    public OrderResponseDto getOrder(Long id, AuthUser user) {
        Order order = accessService.getOrder(id);
        accessService.requireCanView(order, user);
        return buildOrderResponse(order, user);
    }

    /** Manager: every order, newest first, optionally only one status. */
    @Transactional(readOnly = true)
    public List<OrderSummaryDto> listAllOrders(String status, AuthUser user) {
        if (status != null && !ALL_ORDER_STATUSES.contains(status)) {
            throw new BadRequestException("status must be one of PLACED, ACCEPTED, PREPARING, READY, SERVED, CANCELLED");
        }
        List<Order> orders = status == null
                ? orderRepo.findAllByOrderByPlacedAtDesc()
                : orderRepo.findByOrderStatusOrderByPlacedAtDesc(status);
        return toSummaries(orders, user);
    }

    /** Waiter: orders they created plus orders they collaborate on, newest first. */
    @Transactional(readOnly = true)
    public List<OrderSummaryDto> listMyOrders(AuthUser user) {
        Map<Long, Order> byId = new LinkedHashMap<>();
        orderRepo.findByCreatedBy_UserIdOrderByPlacedAtDesc(user.userId())
                .forEach(order -> byId.put(order.orderId, order));
        collaboratorRepo.findByUser_UserId(user.userId())
                .forEach(collaboration -> byId.putIfAbsent(collaboration.order.orderId, collaboration.order));

        List<Order> orders = new ArrayList<>(byId.values());
        orders.sort(Comparator.comparing((Order order) -> order.placedAt).reversed());
        return toSummaries(orders, user);
    }

    /** Chef: incoming orders that nobody has accepted yet (oldest first). */
    @Transactional(readOnly = true)
    public List<OrderSummaryDto> listUnassignedOrders(AuthUser user) {
        return toSummaries(
                orderRepo.findByAssignedChefIsNullAndOrderStatusOrderByPlacedAtAsc(OrderStatus.PLACED), user);
    }

    /** Chef: orders assigned to the logged-in chef, newest first. */
    @Transactional(readOnly = true)
    public List<OrderSummaryDto> listAssignedToMe(AuthUser user) {
        return toSummaries(orderRepo.findByAssignedChef_UserIdOrderByPlacedAtDesc(user.userId()), user);
    }

    // ------------------------------------------------------------------
    // Status changes
    // ------------------------------------------------------------------

    /**
     * A chef accepts an incoming order. The order row is locked, so if two chefs press "accept"
     * at the same time, the second one waits, then sees the order is taken and gets a 409.
     * Only the first chef is assigned.
     */
    @Transactional
    public OrderResponseDto acceptOrder(Long orderId, AuthUser user) {
        Order order = accessService.getOrderForUpdate(orderId);

        if (OrderStatus.CANCELLED.equals(order.orderStatus)) {
            throw new ConflictException("This order was cancelled");
        }
        if (!OrderStatus.PLACED.equals(order.orderStatus) || order.assignedChef != null) {
            throw new ConflictException("This order has already been accepted by a chef");
        }

        User chef = userRepo.findById(user.userId()).orElseThrow(() -> new NotFoundException("User not found"));
        order.assignedChef = chef;
        order.orderStatus = OrderStatus.ACCEPTED;
        order.acceptedAt = LocalDateTime.now();
        orderRepo.save(order);

        eventService.record(order, user.userId(), EventType.ORDER_ACCEPTED, OrderStatus.PLACED,
                OrderStatus.ACCEPTED, "Chef " + chef.fullName + " accepted the order");
        return buildOrderResponse(order, user);
    }

    /** The assigned chef moves the order ACCEPTED -> PREPARING -> READY. */
    @Transactional
    public OrderResponseDto updateStatus(Long orderId, UpdateOrderStatusDto dto, AuthUser user) {
        Order order = accessService.getOrderForUpdate(orderId);

        if (order.assignedChef == null || !order.assignedChef.userId.equals(user.userId())) {
            throw new ForbiddenException("Only the chef assigned to this order can update its status");
        }

        String oldStatus = order.orderStatus;
        String newStatus = dto.orderStatus;
        boolean validStep = (OrderStatus.PREPARING.equals(newStatus) && OrderStatus.ACCEPTED.equals(oldStatus))
                || (OrderStatus.READY.equals(newStatus) && OrderStatus.PREPARING.equals(oldStatus));
        if (!validStep) {
            throw new ConflictException("An order that is " + oldStatus + " cannot be moved to " + newStatus
                    + ". The order is ACCEPTED -> PREPARING -> READY.");
        }

        order.orderStatus = newStatus;
        if (OrderStatus.PREPARING.equals(newStatus)) {
            order.preparingAt = LocalDateTime.now();
        } else {
            order.readyAt = LocalDateTime.now();
        }
        orderRepo.save(order);

        eventService.record(order, user.userId(), EventType.STATUS_CHANGED, oldStatus, newStatus,
                "Order moved from " + oldStatus + " to " + newStatus);
        return buildOrderResponse(order, user);
    }

    /** A waiter with access to the order marks it SERVED once the kitchen has marked it READY. */
    @Transactional
    public OrderResponseDto serveOrder(Long orderId, AuthUser user) {
        Order order = accessService.getOrderForUpdate(orderId);
        accessService.requireWaiterWithAccess(order, user);

        if (!OrderStatus.READY.equals(order.orderStatus)) {
            throw new ConflictException("Only a READY order can be marked as SERVED (this order is "
                    + order.orderStatus + ")");
        }

        order.orderStatus = OrderStatus.SERVED;
        order.servedAt = LocalDateTime.now();
        orderRepo.save(order);
        // The table stays OCCUPIED: the guests are still there and have to pay.
        // It is released when the order is fully paid (see PaymentService).

        eventService.record(order, user.userId(), EventType.ORDER_SERVED, OrderStatus.READY,
                OrderStatus.SERVED, "Order served to the guests");
        return buildOrderResponse(order, user);
    }

    /** Manager, or a waiter with access. Only before preparation starts (PLACED or ACCEPTED). */
    @Transactional
    public OrderResponseDto cancelOrder(Long orderId, CancelOrderDto dto, AuthUser user) {
        Order order = accessService.getOrderForUpdate(orderId);
        accessService.requireManagerOrWaiterWithAccess(order, user);

        boolean cancellable = OrderStatus.PLACED.equals(order.orderStatus)
                || OrderStatus.ACCEPTED.equals(order.orderStatus);
        if (!cancellable) {
            throw new ConflictException("An order can only be cancelled before preparation begins "
                    + "(this order is " + order.orderStatus + ")");
        }

        String oldStatus = order.orderStatus;
        order.orderStatus = OrderStatus.CANCELLED;
        order.cancelledAt = LocalDateTime.now();
        orderRepo.save(order);

        tableService.releaseTableIfFree(order.diningTable.tableId);

        String reason = dto == null ? null : TextUtil.clean(dto.reason);
        eventService.record(order, user.userId(), EventType.ORDER_CANCELLED, oldStatus, OrderStatus.CANCELLED,
                reason == null ? "Order cancelled" : "Order cancelled. Reason: " + reason);
        return buildOrderResponse(order, user);
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------

    private OrderResponseDto buildOrderResponse(Order order, AuthUser user) {
        boolean includePayment = !Role.CHEF.equals(user.role()); // chefs never see payment data
        List<OrderItem> items = itemRepo.findByOrder_OrderIdOrderByAddedAtAsc(order.orderId);
        BigDecimal paid = includePayment ? paymentRepo.totalPaidForOrder(order.orderId) : BigDecimal.ZERO;
        return DtoMapper.toOrderResponseDto(order, items, paid, includePayment);
    }

    private List<OrderSummaryDto> toSummaries(List<Order> orders, AuthUser user) {
        boolean includePayment = !Role.CHEF.equals(user.role());
        return orders.stream()
                .map(order -> DtoMapper.toOrderSummaryDto(
                        order,
                        itemRepo.countByOrder_OrderIdAndItemStatus(order.orderId, ItemStatus.ACTIVE),
                        includePayment))
                .toList();
    }
}
