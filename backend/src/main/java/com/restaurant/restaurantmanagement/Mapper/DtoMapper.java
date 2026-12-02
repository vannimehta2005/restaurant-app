package com.restaurant.restaurantmanagement.Mapper;

import com.restaurant.restaurantmanagement.DTO.menu.CategoryResponseDto;
import com.restaurant.restaurantmanagement.DTO.menu.MenuItemResponseDto;
import com.restaurant.restaurantmanagement.DTO.order.*;
import com.restaurant.restaurantmanagement.DTO.payment.PaymentResponseDto;
import com.restaurant.restaurantmanagement.DTO.table.TableResponseDto;
import com.restaurant.restaurantmanagement.DTO.user.UserResponseDto;
import com.restaurant.restaurantmanagement.Model.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * Converts entities into response DTOs, so the frontend only gets the fields it needs.
 * (passwordHash is never copied anywhere in this class.)
 */
public final class DtoMapper {

    private DtoMapper() {
    }

    public static UserResponseDto toUserDto(User user) {
        UserResponseDto dto = new UserResponseDto();
        dto.userId = user.userId;
        dto.fullName = user.fullName;
        dto.email = user.email;
        dto.role = user.role;
        dto.phone = user.phone;
        dto.isActive = user.isActive;
        dto.createdAt = user.createdAt;
        return dto;
    }

    public static TableResponseDto toTableDto(DiningTable table) {
        TableResponseDto dto = new TableResponseDto();
        dto.tableId = table.tableId;
        dto.tableNumber = table.tableNumber;
        dto.capacity = table.capacity;
        dto.tableStatus = table.tableStatus;
        dto.createdAt = table.createdAt;
        return dto;
    }

    public static CategoryResponseDto toCategoryDto(MenuCategory category) {
        CategoryResponseDto dto = new CategoryResponseDto();
        dto.categoryId = category.categoryId;
        dto.categoryName = category.categoryName;
        dto.description = category.description;
        dto.isActive = category.isActive;
        return dto;
    }

    public static MenuItemResponseDto toMenuItemDto(MenuItem item) {
        MenuItemResponseDto dto = new MenuItemResponseDto();
        dto.itemId = item.itemId;
        dto.categoryId = item.category.categoryId;
        dto.categoryName = item.category.categoryName;
        dto.itemName = item.itemName;
        dto.description = item.description;
        dto.price = item.price;
        dto.isAvailable = item.isAvailable;
        dto.createdAt = item.createdAt;
        dto.updatedAt = item.updatedAt;
        return dto;
    }

    public static OrderItemResponseDto toOrderItemDto(OrderItem item) {
        OrderItemResponseDto dto = new OrderItemResponseDto();
        dto.orderItemId = item.orderItemId;
        dto.menuItemId = item.menuItem.itemId;
        dto.itemName = item.itemNameSnapshot;
        dto.quantity = item.quantity;
        dto.unitPrice = item.unitPrice;
        dto.itemTotal = item.itemTotal;
        dto.specialInstructions = item.specialInstructions;
        dto.itemStatus = item.itemStatus;
        dto.voidReason = item.voidReason;
        dto.addedAt = item.addedAt;
        dto.voidedAt = item.voidedAt;
        return dto;
    }

    /** includePayment is false for chefs: they must not see payment data. */
    public static OrderSummaryDto toOrderSummaryDto(Order order, long itemCount, boolean includePayment) {
        OrderSummaryDto dto = new OrderSummaryDto();
        dto.orderId = order.orderId;
        dto.orderNumber = order.orderNumber;
        dto.tableId = order.diningTable.tableId;
        dto.tableNumber = order.diningTable.tableNumber;
        dto.createdByName = order.createdBy.fullName;
        dto.assignedChefName = order.assignedChef == null ? null : order.assignedChef.fullName;
        dto.orderStatus = order.orderStatus;
        dto.paymentStatus = includePayment ? order.paymentStatus : null;
        dto.totalAmount = order.totalAmount;
        dto.itemCount = itemCount;
        dto.notes = order.notes;
        dto.placedAt = order.placedAt;
        return dto;
    }

    /**
     * @param paidAmount     total paid so far (ignored when includePayment is false)
     * @param includePayment false for chefs: paymentStatus, paidAmount and outstandingAmount are left out
     */
    public static OrderResponseDto toOrderResponseDto(Order order, List<OrderItem> items, BigDecimal paidAmount,
                                                      boolean includePayment) {
        OrderResponseDto dto = new OrderResponseDto();
        dto.orderId = order.orderId;
        dto.orderNumber = order.orderNumber;
        dto.tableId = order.diningTable.tableId;
        dto.tableNumber = order.diningTable.tableNumber;
        dto.createdById = order.createdBy.userId;
        dto.createdByName = order.createdBy.fullName;
        if (order.assignedChef != null) {
            dto.assignedChefId = order.assignedChef.userId;
            dto.assignedChefName = order.assignedChef.fullName;
        }
        dto.orderStatus = order.orderStatus;
        dto.totalAmount = order.totalAmount;
        if (includePayment) {
            dto.paymentStatus = order.paymentStatus;
            dto.paidAmount = paidAmount;
            dto.outstandingAmount = order.totalAmount.subtract(paidAmount);
        }
        dto.notes = order.notes;
        dto.placedAt = order.placedAt;
        dto.acceptedAt = order.acceptedAt;
        dto.preparingAt = order.preparingAt;
        dto.readyAt = order.readyAt;
        dto.servedAt = order.servedAt;
        dto.cancelledAt = order.cancelledAt;
        dto.items = items.stream().map(DtoMapper::toOrderItemDto).toList();
        return dto;
    }

    public static PaymentResponseDto toPaymentDto(Payment payment) {
        PaymentResponseDto dto = new PaymentResponseDto();
        dto.paymentId = payment.paymentId;
        dto.orderId = payment.order.orderId;
        dto.orderNumber = payment.order.orderNumber;
        dto.amount = payment.amount;
        dto.paymentMethod = payment.paymentMethod;
        dto.transactionReference = payment.transactionReference;
        dto.recordedById = payment.recordedBy.userId;
        dto.recordedByName = payment.recordedBy.fullName;
        dto.paymentTime = payment.paymentTime;
        dto.createdAt = payment.createdAt;
        return dto;
    }

    public static OrderEventResponseDto toEventDto(OrderEvent event) {
        OrderEventResponseDto dto = new OrderEventResponseDto();
        dto.eventId = event.eventId;
        dto.eventType = event.eventType;
        dto.oldValue = event.oldValue;
        dto.newValue = event.newValue;
        dto.eventDescription = event.eventDescription;
        dto.performedById = event.performedBy.userId;
        dto.performedByName = event.performedBy.fullName;
        dto.eventTime = event.eventTime;
        return dto;
    }

    public static CollaboratorResponseDto toCollaboratorDto(OrderCollaborator collaborator) {
        CollaboratorResponseDto dto = new CollaboratorResponseDto();
        dto.collaboratorId = collaborator.collaboratorId;
        dto.orderId = collaborator.order.orderId;
        dto.userId = collaborator.user.userId;
        dto.fullName = collaborator.user.fullName;
        dto.addedById = collaborator.addedBy.userId;
        dto.addedByName = collaborator.addedBy.fullName;
        dto.addedAt = collaborator.addedAt;
        return dto;
    }
}
