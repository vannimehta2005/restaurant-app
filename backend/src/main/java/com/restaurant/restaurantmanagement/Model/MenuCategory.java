package com.restaurant.restaurantmanagement.Model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.util.List;

@Entity
@Table(name = "MenuCategory")
public class MenuCategory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long categoryId;

    @Column(nullable = false)
    public String categoryName;

    public String description;

    @Column(nullable = false)
    public Boolean isActive;

    @OneToMany(mappedBy = "category")
    @JsonIgnore
    public List<MenuItem> menuItems;
}
