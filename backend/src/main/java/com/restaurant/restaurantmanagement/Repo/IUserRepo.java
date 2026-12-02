package com.restaurant.restaurantmanagement.Repo;

import com.restaurant.restaurantmanagement.Model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface IUserRepo extends JpaRepository<User, Long> {

    // login / lookup by email
    Optional<User> findByEmail(String email);

    // check duplicate email before registering
    boolean existsByEmail(String email);

    // same check, but ignoring the user being edited
    boolean existsByEmailAndUserIdNot(String email, Long userId);

    // is there at least one user with this role (used to create the first manager)
    boolean existsByRole(String role);

    // all users with a role (MANAGER, WAITER, CHEF)
    List<User> findByRole(String role);

    // only active / inactive users
    List<User> findByIsActive(Boolean isActive);

    // e.g. all active chefs
    List<User> findByRoleAndIsActive(String role, Boolean isActive);
}
