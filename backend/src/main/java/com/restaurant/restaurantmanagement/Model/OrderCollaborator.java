package com.restaurant.restaurantmanagement.Model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "OrderCollaborator",
        // the same user can be added to the same order only once
        uniqueConstraints = @UniqueConstraint(columnNames = {"order_id", "user_id"})
)
public class OrderCollaborator {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long collaboratorId;

    @ManyToOne
    @JoinColumn(name = "order_id", nullable = false)
    public Order order;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    public User user;

    @ManyToOne
    @JoinColumn(name = "added_by", nullable = false)
    public User addedBy;

    @Column(nullable = false)
    public LocalDateTime addedAt;
}
