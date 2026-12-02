package com.restaurant.restaurantmanagement.Repo;

import com.restaurant.restaurantmanagement.Model.DiningTable;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.List;
import java.util.Optional;

public interface IDiningTableRepo extends JpaRepository<DiningTable, Long> {

    Optional<DiningTable> findByTableNumber(String tableNumber);

    boolean existsByTableNumber(String tableNumber);

    // same check, but ignoring the table being edited
    boolean existsByTableNumberAndTableIdNot(String tableNumber, Long tableId);

    // AVAILABLE, OCCUPIED or RESERVED
    List<DiningTable> findByTableStatus(String tableStatus);

    // tables that can seat at least this many people
    List<DiningTable> findByCapacityGreaterThanEqual(Integer capacity);

    // e.g. available tables for a group of 4
    List<DiningTable> findByTableStatusAndCapacityGreaterThanEqual(String tableStatus, Integer capacity);

    // Loads the table and locks its row until the transaction ends (SELECT ... FOR UPDATE).
    // Stops two waiters from taking the same table at the same moment.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<DiningTable> findWithLockByTableId(Long tableId);
}
