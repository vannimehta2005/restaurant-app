package com.restaurant.restaurantmanagement.Repo;

import com.restaurant.restaurantmanagement.Model.OrderEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface IOrderEventRepo extends JpaRepository<OrderEvent, Long> {

    // history of an order, oldest first
    List<OrderEvent> findByOrder_OrderIdOrderByEventTimeAsc(Long orderId);

    // everything a user has done
    List<OrderEvent> findByPerformedBy_UserId(Long userId);

    // all events of one type
    List<OrderEvent> findByEventType(String eventType);
}
