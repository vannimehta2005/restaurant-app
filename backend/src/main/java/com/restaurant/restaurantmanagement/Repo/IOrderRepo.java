package com.restaurant.restaurantmanagement.Repo;

import com.restaurant.restaurantmanagement.Model.Order;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface IOrderRepo extends JpaRepository<Order, Long> {

    Optional<Order> findByOrderNumber(String orderNumber);

    boolean existsByOrderNumber(String orderNumber);

    // PLACED, ACCEPTED, PREPARING, READY, SERVED or CANCELLED
    List<Order> findByOrderStatus(String orderStatus);

    // UNPAID, PARTIALLY_PAID or PAID
    List<Order> findByPaymentStatus(String paymentStatus);

    // all orders of a table
    List<Order> findByDiningTable_TableId(Long tableId);

    // e.g. running orders of a table (pass the statuses that count as "running")
    List<Order> findByDiningTable_TableIdAndOrderStatusIn(Long tableId, List<String> orderStatuses);

    // orders created by a waiter/manager
    List<Order> findByCreatedBy_UserId(Long userId);

    // orders assigned to a chef
    List<Order> findByAssignedChef_UserId(Long userId);

    // orders not yet assigned to any chef
    List<Order> findByAssignedChefIsNull();

    // orders placed in a time range (e.g. today's orders)
    List<Order> findByPlacedAtBetween(LocalDateTime start, LocalDateTime end);

    // ---- added for the REST API ----

    // Loads the order and locks its row until the transaction ends (SELECT ... FOR UPDATE).
    // Used wherever two requests could change the same order at once (accept, status, payment...).
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Order> findWithLockByOrderId(Long orderId);

    List<Order> findAllByOrderByPlacedAtDesc();

    List<Order> findByOrderStatusOrderByPlacedAtDesc(String orderStatus);

    List<Order> findByCreatedBy_UserIdOrderByPlacedAtDesc(Long userId);

    List<Order> findByAssignedChef_UserIdOrderByPlacedAtDesc(Long userId);

    // the chefs' "incoming orders" list (oldest first)
    List<Order> findByAssignedChefIsNullAndOrderStatusOrderByPlacedAtAsc(String orderStatus);

    boolean existsByDiningTable_TableId(Long tableId);

    boolean existsByDiningTable_TableIdAndOrderStatusIn(Long tableId, Collection<String> orderStatuses);

    // e.g. a table still has an order that was SERVED but not yet fully PAID
    boolean existsByDiningTable_TableIdAndOrderStatusAndPaymentStatusNot(
            Long tableId, String orderStatus, String paymentStatus);

    // sales report: orders served in a time range
    List<Order> findByOrderStatusAndServedAtBetween(String orderStatus, LocalDateTime start, LocalDateTime end);
}
