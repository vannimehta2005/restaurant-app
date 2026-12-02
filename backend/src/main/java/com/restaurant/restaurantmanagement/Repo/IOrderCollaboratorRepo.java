package com.restaurant.restaurantmanagement.Repo;

import com.restaurant.restaurantmanagement.Model.OrderCollaborator;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface IOrderCollaboratorRepo extends JpaRepository<OrderCollaborator, Long> {

    // everyone working on an order
    List<OrderCollaborator> findByOrder_OrderId(Long orderId);

    // all orders a user collaborates on
    List<OrderCollaborator> findByUser_UserId(Long userId);

    // find one specific collaboration
    Optional<OrderCollaborator> findByOrder_OrderIdAndUser_UserId(Long orderId, Long userId);

    // check before adding, to avoid breaking the unique (order, user) constraint
    boolean existsByOrder_OrderIdAndUser_UserId(Long orderId, Long userId);

    // ---- added for the REST API ----

    List<OrderCollaborator> findByOrder_OrderIdOrderByAddedAtAsc(Long orderId);
}
