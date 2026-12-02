package com.restaurant.restaurantmanagement.Model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "MenuItem")
public class MenuItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long itemId;

    @ManyToOne
    @JoinColumn(name = "category_id", nullable = false)
    public MenuCategory category;

    @Column(nullable = false)
    public String itemName;

    public String description;

    @Column(nullable = false, precision = 10, scale = 2)
    public BigDecimal price;

    @Column(nullable = false)
    public Boolean isAvailable;

    @Column(nullable = false)
    public LocalDateTime createdAt;

    public LocalDateTime updatedAt;

    @OneToMany(mappedBy = "menuItem")
    @JsonIgnore
    public List<OrderItem> orderItems;
}
