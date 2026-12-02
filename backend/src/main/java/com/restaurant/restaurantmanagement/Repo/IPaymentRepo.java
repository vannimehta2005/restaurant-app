package com.restaurant.restaurantmanagement.Repo;

import com.restaurant.restaurantmanagement.Model.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface IPaymentRepo extends JpaRepository<Payment, Long> {

    // all payments made for an order
    List<Payment> findByOrder_OrderId(Long orderId);

    // payments recorded by a user
    List<Payment> findByRecordedBy_UserId(Long userId);

    // CASH, UPI, CARD or OTHER
    List<Payment> findByPaymentMethod(String paymentMethod);

    // payments in a time range (e.g. daily collection)
    List<Payment> findByPaymentTimeBetween(LocalDateTime start, LocalDateTime end);

    // ---- added for the REST API ----

    List<Payment> findByOrder_OrderIdOrderByPaymentTimeAsc(Long orderId);

    // total paid so far for an order (a default method: Spring runs the query above and adds it up)
    default BigDecimal totalPaidForOrder(Long orderId) {
        return findByOrder_OrderId(orderId).stream()
                .map(payment -> payment.amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
