package com.restaurant.restaurantmanagement.Model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "Payment")
public class Payment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long paymentId;

    @ManyToOne
    @JoinColumn(name = "order_id", nullable = false)
    public Order order;

    @ManyToOne
    @JoinColumn(name = "recorded_by", nullable = false)
    public User recordedBy;

    @Column(nullable = false, precision = 10, scale = 2)
    public BigDecimal amount;

    // CASH, UPI, CARD or OTHER
    @Column(nullable = false)
    public String paymentMethod;

    public String transactionReference;

    @Column(nullable = false)
    public LocalDateTime paymentTime;

    @Column(nullable = false)
    public LocalDateTime createdAt;
}
