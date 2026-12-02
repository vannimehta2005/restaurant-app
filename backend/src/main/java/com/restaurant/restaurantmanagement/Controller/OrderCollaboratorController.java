package com.restaurant.restaurantmanagement.Controller;

import com.restaurant.restaurantmanagement.DTO.common.MessageResponseDto;
import com.restaurant.restaurantmanagement.DTO.order.AddCollaboratorDto;
import com.restaurant.restaurantmanagement.DTO.order.CollaboratorResponseDto;
import com.restaurant.restaurantmanagement.Security.AuthUser;
import com.restaurant.restaurantmanagement.Service.OrderCollaboratorService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** H. Collaborators - manager or a waiter with access to the order. Chefs have no access. */
@RestController
@RequestMapping("/api/orders/{orderId}/collaborators")
@PreAuthorize("hasAnyRole('MANAGER','WAITER')")
public class OrderCollaboratorController {

    private final OrderCollaboratorService collaboratorService;

    public OrderCollaboratorController(OrderCollaboratorService collaboratorService) {
        this.collaboratorService = collaboratorService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CollaboratorResponseDto add(@PathVariable Long orderId, @Valid @RequestBody AddCollaboratorDto dto,
                                       @AuthenticationPrincipal AuthUser currentUser) {
        return collaboratorService.addCollaborator(orderId, dto, currentUser);
    }

    @GetMapping
    public List<CollaboratorResponseDto> list(@PathVariable Long orderId,
                                              @AuthenticationPrincipal AuthUser currentUser) {
        return collaboratorService.listCollaborators(orderId, currentUser);
    }

    @DeleteMapping("/{userId}")
    public MessageResponseDto remove(@PathVariable Long orderId, @PathVariable Long userId,
                                     @AuthenticationPrincipal AuthUser currentUser) {
        collaboratorService.removeCollaborator(orderId, userId, currentUser);
        return new MessageResponseDto("Collaborator removed");
    }
}
