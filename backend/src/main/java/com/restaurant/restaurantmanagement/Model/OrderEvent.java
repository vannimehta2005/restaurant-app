package com.restaurant.restaurantmanagement.Model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "OrderEvent")
public class OrderEvent {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long eventId;

    @ManyToOne
    @JoinColumn(name = "order_id", nullable = false)
    public Order order;

    @ManyToOne
    @JoinColumn(name = "performed_by", nullable = false)
    public User performedBy;

    @Column(nullable = false)
    public String eventType;

    public String oldValue;

    public String newValue;

    public String eventDescription;

    @Column(nullable = false)
    public LocalDateTime eventTime;
}
