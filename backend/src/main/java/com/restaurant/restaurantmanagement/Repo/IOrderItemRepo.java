package com.restaurant.restaurantmanagement.Repo;

import com.restaurant.restaurantmanagement.Model.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface IOrderItemRepo extends JpaRepository<OrderItem, Long> {

    // all items of an order
    List<OrderItem> findByOrder_OrderId(Long orderId);

    // ACTIVE or VOIDED items of an order
    List<OrderItem> findByOrder_OrderIdAndItemStatus(Long orderId, String itemStatus);

    // every order line that used a menu item
    List<OrderItem> findByMenuItem_ItemId(Long itemId);

    // ---- added for the REST API ----

    List<OrderItem> findByOrder_OrderIdOrderByAddedAtAsc(Long orderId);

    long countByOrder_OrderIdAndItemStatus(Long orderId, String itemStatus);

    // a menu item that appears in any order can no longer be deleted
    boolean existsByMenuItem_ItemId(Long itemId);

    // an item, but only if it really belongs to that order
    Optional<OrderItem> findByOrderItemIdAndOrder_OrderId(Long orderItemId, Long orderId);

    // top-selling report: items of orders placed in a time range
    List<OrderItem> findByItemStatusAndOrder_PlacedAtBetween(String itemStatus, LocalDateTime start, LocalDateTime end);
}
