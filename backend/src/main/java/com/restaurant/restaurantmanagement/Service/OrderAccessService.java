package com.restaurant.restaurantmanagement.Service;

import com.restaurant.restaurantmanagement.Exceptions.ForbiddenException;
import com.restaurant.restaurantmanagement.Exceptions.NotFoundException;
import com.restaurant.restaurantmanagement.Model.Order;
import com.restaurant.restaurantmanagement.Repo.IOrderCollaboratorRepo;
import com.restaurant.restaurantmanagement.Repo.IOrderRepo;
import com.restaurant.restaurantmanagement.Security.AuthUser;
import com.restaurant.restaurantmanagement.Util.AppConstants.OrderStatus;
import com.restaurant.restaurantmanagement.Util.AppConstants.Role;
import org.springframework.stereotype.Service;

/**
 * Decides who may touch which order. One place, so every service uses the same rules.
 *
 * A WAITER "has access" to an order when they created it or were added as a collaborator.
 * (The controllers already block wrong roles with @PreAuthorize; these checks add the
 * per-order rules on top.)
 */
@Service
public class OrderAccessService {

    private final IOrderRepo orderRepo;
    private final IOrderCollaboratorRepo collaboratorRepo;

    public OrderAccessService(IOrderRepo orderRepo, IOrderCollaboratorRepo collaboratorRepo) {
        this.orderRepo = orderRepo;
        this.collaboratorRepo = collaboratorRepo;
    }

    public Order getOrder(Long orderId) {
        return orderRepo.findById(orderId)
                .orElseThrow(() -> new NotFoundException("Order not found with id " + orderId));
    }

    /** Same as getOrder, but locks the order row until the transaction ends. */
    public Order getOrderForUpdate(Long orderId) {
        return orderRepo.findWithLockByOrderId(orderId)
                .orElseThrow(() -> new NotFoundException("Order not found with id " + orderId));
    }

    public boolean waiterHasAccess(Order order, Long userId) {
        if (order.createdBy.userId.equals(userId)) {
            return true;
        }
        return collaboratorRepo.existsByOrder_OrderIdAndUser_UserId(order.orderId, userId);
    }

    /** MANAGER always; WAITER only for orders they created or collaborate on. */
    public void requireManagerOrWaiterWithAccess(Order order, AuthUser user) {
        if (Role.MANAGER.equals(user.role())) {
            return;
        }
        if (Role.WAITER.equals(user.role()) && waiterHasAccess(order, user.userId())) {
            return;
        }
        throw new ForbiddenException("You do not have access to this order");
    }

    /** WAITER only, and only for orders they created or collaborate on. */
    public void requireWaiterWithAccess(Order order, AuthUser user) {
        if (Role.WAITER.equals(user.role()) && waiterHasAccess(order, user.userId())) {
            return;
        }
        throw new ForbiddenException("Only a waiter who created or collaborates on this order can do this");
    }

    /**
     * Who may look at an order:
     *  - MANAGER: any order
     *  - WAITER: orders they created or collaborate on
     *  - CHEF: incoming (unassigned, PLACED) orders, and orders assigned to them
     */
    public void requireCanView(Order order, AuthUser user) {
        if (Role.MANAGER.equals(user.role())) {
            return;
        }
        if (Role.WAITER.equals(user.role()) && waiterHasAccess(order, user.userId())) {
            return;
        }
        if (Role.CHEF.equals(user.role())) {
            boolean assignedToMe = order.assignedChef != null && order.assignedChef.userId.equals(user.userId());
            boolean incoming = order.assignedChef == null && OrderStatus.PLACED.equals(order.orderStatus);
            if (assignedToMe || incoming) {
                return;
            }
        }
        throw new ForbiddenException("You do not have access to this order");
    }
}
