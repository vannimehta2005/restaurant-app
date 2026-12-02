package com.restaurant.restaurantmanagement.Model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "User")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long userId;

    @Column(nullable = false)
    public String fullName;

    @Column(nullable = false, unique = true)
    public String email;

    @Column(nullable = false)
    public String passwordHash;

    // MANAGER, WAITER or CHEF
    @Column(nullable = false)
    public String role;

    public String phone;

    @Column(nullable = false)
    public Boolean isActive;

    @Column(nullable = false)
    public LocalDateTime createdAt;

    // orders this user created (as waiter/manager)
    @OneToMany(mappedBy = "createdBy")
    @JsonIgnore
    public List<Order> createdOrders;

    // orders assigned to this user (as chef)
    @OneToMany(mappedBy = "assignedChef")
    @JsonIgnore
    public List<Order> assignedOrders;

    // orders this user collaborates on
    @OneToMany(mappedBy = "user")
    @JsonIgnore
    public List<OrderCollaborator> collaborations;
}
