package com.restaurant.restaurantmanagement.Model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "DiningTable")
public class DiningTable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long tableId;

    @Column(nullable = false, unique = true)
    public String tableNumber;

    @Column(nullable = false)
    public Integer capacity;

    // AVAILABLE, OCCUPIED or RESERVED
    @Column(nullable = false)
    public String tableStatus;

    @Column(nullable = false)
    public LocalDateTime createdAt;

    @OneToMany(mappedBy = "diningTable")
    @JsonIgnore
    public List<Order> orders;
}
