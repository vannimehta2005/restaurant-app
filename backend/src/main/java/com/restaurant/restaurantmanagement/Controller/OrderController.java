package com.restaurant.restaurantmanagement.Controller;

import com.restaurant.restaurantmanagement.DTO.order.*;
import com.restaurant.restaurantmanagement.Security.AuthUser;
import com.restaurant.restaurantmanagement.Service.OrderEventService;
import com.restaurant.restaurantmanagement.Service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * F. Orders and K. History.
 * Who may do what is set here by role; "does this waiter have access to THIS order" is checked in the service.
 */
@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;
    private final OrderEventService eventService;

    public OrderController(OrderService orderService, OrderEventService eventService) {
        this.orderService = orderService;
        this.eventService = eventService;
    }

    @PostMapping
    @PreAuthorize("hasRole('WAITER')")
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponseDto create(@Valid @RequestBody CreateOrderDto dto,
                                   @AuthenticationPrincipal AuthUser currentUser) {
        return orderService.createOrder(dto, currentUser);
    }

    @GetMapping
    @PreAuthorize("hasRole('MANAGER')")
    public List<OrderSummaryDto> listAll(@RequestParam(required = false) String status,
                                         @AuthenticationPrincipal AuthUser currentUser) {
        return orderService.listAllOrders(status, currentUser);
    }

    @GetMapping("/my-orders")
    @PreAuthorize("hasRole('WAITER')")
    public List<OrderSummaryDto> myOrders(@AuthenticationPrincipal AuthUser currentUser) {
        return orderService.listMyOrders(currentUser);
    }

    @GetMapping("/unassigned")
    @PreAuthorize("hasRole('CHEF')")
    public List<OrderSummaryDto> unassigned(@AuthenticationPrincipal AuthUser currentUser) {
        return orderService.listUnassignedOrders(currentUser);
    }

    @GetMapping("/assigned-to-me")
    @PreAuthorize("hasRole('CHEF')")
    public List<OrderSummaryDto> assignedToMe(@AuthenticationPrincipal AuthUser currentUser) {
        return orderService.listAssignedToMe(currentUser);
    }

    @GetMapping("/{id}")
    public OrderResponseDto get(@PathVariable Long id, @AuthenticationPrincipal AuthUser currentUser) {
        return orderService.getOrder(id, currentUser);
    }

    @PatchMapping("/{id}/accept")
    @PreAuthorize("hasRole('CHEF')")
    public OrderResponseDto accept(@PathVariable Long id, @AuthenticationPrincipal AuthUser currentUser) {
        return orderService.acceptOrder(id, currentUser);
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('CHEF')")
    public OrderResponseDto updateStatus(@PathVariable Long id, @Valid @RequestBody UpdateOrderStatusDto dto,
                                         @AuthenticationPrincipal AuthUser currentUser) {
        return orderService.updateStatus(id, dto, currentUser);
    }

    @PatchMapping("/{id}/serve")
    @PreAuthorize("hasRole('WAITER')")
    public OrderResponseDto serve(@PathVariable Long id, @AuthenticationPrincipal AuthUser currentUser) {
        return orderService.serveOrder(id, currentUser);
    }

    @PatchMapping("/{id}/cancel")
    @PreAuthorize("hasAnyRole('MANAGER','WAITER')")
    public OrderResponseDto cancel(@PathVariable Long id, @Valid @RequestBody(required = false) CancelOrderDto dto,
                                   @AuthenticationPrincipal AuthUser currentUser) {
        return orderService.cancelOrder(id, dto, currentUser);
    }

    @GetMapping("/{id}/history")
    public List<OrderEventResponseDto> history(@PathVariable Long id, @AuthenticationPrincipal AuthUser currentUser) {
        return eventService.getHistory(id, currentUser);
    }
}
