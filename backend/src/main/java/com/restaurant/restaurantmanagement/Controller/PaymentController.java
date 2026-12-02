package com.restaurant.restaurantmanagement.Controller;

import com.restaurant.restaurantmanagement.DTO.payment.CreatePaymentDto;
import com.restaurant.restaurantmanagement.DTO.payment.PaymentResponseDto;
import com.restaurant.restaurantmanagement.Security.AuthUser;
import com.restaurant.restaurantmanagement.Service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** I. Payments - MANAGER and WAITER only. A chef can never reach these endpoints. */
@RestController
@RequestMapping("/api")
@PreAuthorize("hasAnyRole('MANAGER','WAITER')")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/orders/{orderId}/payments")
    @ResponseStatus(HttpStatus.CREATED)
    public PaymentResponseDto record(@PathVariable Long orderId, @Valid @RequestBody CreatePaymentDto dto,
                                     @AuthenticationPrincipal AuthUser currentUser) {
        return paymentService.recordPayment(orderId, dto, currentUser);
    }

    @GetMapping("/orders/{orderId}/payments")
    public List<PaymentResponseDto> list(@PathVariable Long orderId, @AuthenticationPrincipal AuthUser currentUser) {
        return paymentService.listPayments(orderId, currentUser);
    }

    @GetMapping("/payments/{paymentId}")
    public PaymentResponseDto get(@PathVariable Long paymentId, @AuthenticationPrincipal AuthUser currentUser) {
        return paymentService.getPayment(paymentId, currentUser);
    }
}
