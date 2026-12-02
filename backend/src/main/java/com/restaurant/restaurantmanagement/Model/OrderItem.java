package com.restaurant.restaurantmanagement.Model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "OrderItem")
public class OrderItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long orderItemId;

    @ManyToOne
    @JoinColumn(name = "order_id", nullable = false)
    public Order order;

    @ManyToOne
    @JoinColumn(name = "item_id", nullable = false)
    public MenuItem menuItem;

    // item name copied at order time so old orders don't change if the menu is renamed
    @Column(nullable = false)
    public String itemNameSnapshot;

    @Column(nullable = false)
    public Integer quantity;

    @Column(nullable = false, precision = 10, scale = 2)
    public BigDecimal unitPrice;

    @Column(nullable = false, precision = 10, scale = 2)
    public BigDecimal itemTotal;

    public String specialInstructions;

    // ACTIVE or VOIDED
    @Column(nullable = false)
    public String itemStatus;

    public String voidReason;

    @Column(nullable = false)
    public LocalDateTime addedAt;

    public LocalDateTime voidedAt;
}
