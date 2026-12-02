package com.restaurant.restaurantmanagement.Controller;

import com.restaurant.restaurantmanagement.DTO.order.AddOrderItemDto;
import com.restaurant.restaurantmanagement.DTO.order.OrderItemResponseDto;
import com.restaurant.restaurantmanagement.DTO.order.UpdateOrderItemDto;
import com.restaurant.restaurantmanagement.DTO.order.VoidOrderItemDto;
import com.restaurant.restaurantmanagement.Security.AuthUser;
import com.restaurant.restaurantmanagement.Service.OrderItemService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** G. Items inside an order. Waiters change items; anyone who can view the order can list them. */
@RestController
@RequestMapping("/api/orders/{orderId}/items")
public class OrderItemController {

    private final OrderItemService itemService;

    public OrderItemController(OrderItemService itemService) {
        this.itemService = itemService;
    }

    @PostMapping
    @PreAuthorize("hasRole('WAITER')")
    @ResponseStatus(HttpStatus.CREATED)
    public OrderItemResponseDto add(@PathVariable Long orderId, @Valid @RequestBody AddOrderItemDto dto,
                                    @AuthenticationPrincipal AuthUser currentUser) {
        return itemService.addItem(orderId, dto, currentUser);
    }

    @GetMapping
    public List<OrderItemResponseDto> list(@PathVariable Long orderId, @AuthenticationPrincipal AuthUser currentUser) {
        return itemService.listItems(orderId, currentUser);
    }

    @PatchMapping("/{itemId}")
    @PreAuthorize("hasRole('WAITER')")
    public OrderItemResponseDto update(@PathVariable Long orderId, @PathVariable Long itemId,
                                       @Valid @RequestBody UpdateOrderItemDto dto,
                                       @AuthenticationPrincipal AuthUser currentUser) {
        return itemService.updateItem(orderId, itemId, dto, currentUser);
    }

    @PatchMapping("/{itemId}/void")
    @PreAuthorize("hasRole('WAITER')")
    public OrderItemResponseDto voidItem(@PathVariable Long orderId, @PathVariable Long itemId,
                                         @Valid @RequestBody VoidOrderItemDto dto,
                                         @AuthenticationPrincipal AuthUser currentUser) {
        return itemService.voidItem(orderId, itemId, dto, currentUser);
    }
}
