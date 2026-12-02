package com.restaurant.restaurantmanagement.Model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Entity
// "Order" is a reserved word in MySQL, so the table name is wrapped in backticks
@Table(name = "`Order`")
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long orderId;

    @Column(nullable = false, unique = true)
    public String orderNumber;

    @ManyToOne
    @JoinColumn(name = "table_id", nullable = false)
    public DiningTable diningTable;

    @ManyToOne
    @JoinColumn(name = "created_by", nullable = false)
    public User createdBy;

    // stays NULL until a chef is assigned
    @ManyToOne
    @JoinColumn(name = "assigned_chef", nullable = true)
    public User assignedChef;

    // PLACED, ACCEPTED, PREPARING, READY, SERVED or CANCELLED
    @Column(nullable = false)
    public String orderStatus;

    // UNPAID, PARTIALLY_PAID or PAID
    @Column(nullable = false)
    public String paymentStatus;

    @Column(nullable = false, precision = 10, scale = 2)
    public BigDecimal totalAmount;

    public String notes;

    @Column(nullable = false)
    public LocalDateTime placedAt;

    public LocalDateTime acceptedAt;

    // set when the chef starts preparing / marks the order ready
    public LocalDateTime preparingAt;

    public LocalDateTime readyAt;

    public LocalDateTime servedAt;

    public LocalDateTime cancelledAt;

    @OneToMany(mappedBy = "order")
    @JsonIgnore
    public List<OrderItem> orderItems;

    @OneToMany(mappedBy = "order")
    @JsonIgnore
    public List<Payment> payments;

    @OneToMany(mappedBy = "order")
    @JsonIgnore
    public List<OrderEvent> events;

    @OneToMany(mappedBy = "order")
    @JsonIgnore
    public List<OrderCollaborator> collaborators;
}
