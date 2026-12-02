package com.restaurant.restaurantmanagement.Service;

import com.restaurant.restaurantmanagement.DTO.payment.CreatePaymentDto;
import com.restaurant.restaurantmanagement.DTO.payment.PaymentResponseDto;
import com.restaurant.restaurantmanagement.Exceptions.BadRequestException;
import com.restaurant.restaurantmanagement.Exceptions.ConflictException;
import com.restaurant.restaurantmanagement.Exceptions.NotFoundException;
import com.restaurant.restaurantmanagement.Mapper.DtoMapper;
import com.restaurant.restaurantmanagement.Model.Order;
import com.restaurant.restaurantmanagement.Model.Payment;
import com.restaurant.restaurantmanagement.Model.User;
import com.restaurant.restaurantmanagement.Repo.IOrderRepo;
import com.restaurant.restaurantmanagement.Repo.IPaymentRepo;
import com.restaurant.restaurantmanagement.Repo.IUserRepo;
import com.restaurant.restaurantmanagement.Security.AuthUser;
import com.restaurant.restaurantmanagement.Util.AppConstants.EventType;
import com.restaurant.restaurantmanagement.Util.AppConstants.OrderStatus;
import com.restaurant.restaurantmanagement.Util.AppConstants.PaymentStatus;
import com.restaurant.restaurantmanagement.Util.TextUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Payments are only ever ADDED. A payment row is never edited or deleted;
 * the order's paymentStatus is worked out from the sum of its payments.
 * Chefs never reach this class (blocked in PaymentController).
 */
@Service
public class PaymentService {

    private final IPaymentRepo paymentRepo;
    private final IOrderRepo orderRepo;
    private final IUserRepo userRepo;
    private final OrderAccessService accessService;
    private final OrderEventService eventService;
    private final DiningTableService tableService;

    public PaymentService(IPaymentRepo paymentRepo, IOrderRepo orderRepo, IUserRepo userRepo,
                          OrderAccessService accessService, OrderEventService eventService,
                          DiningTableService tableService) {
        this.paymentRepo = paymentRepo;
        this.orderRepo = orderRepo;
        this.userRepo = userRepo;
        this.accessService = accessService;
        this.eventService = eventService;
        this.tableService = tableService;
    }

    @Transactional
    public PaymentResponseDto recordPayment(Long orderId, CreatePaymentDto dto, AuthUser user) {
        // Lock the order so two payments at the same moment cannot both pass the "outstanding" check.
        Order order = accessService.getOrderForUpdate(orderId);
        accessService.requireManagerOrWaiterWithAccess(order, user);

        if (!OrderStatus.SERVED.equals(order.orderStatus)) {
            throw new ConflictException("Payments can only be recorded after the order is SERVED (this order is "
                    + order.orderStatus + ")");
        }

        BigDecimal paidBefore = paymentRepo.totalPaidForOrder(orderId);
        BigDecimal outstanding = order.totalAmount.subtract(paidBefore);
        if (outstanding.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ConflictException("This order is already fully paid");
        }

        BigDecimal amount = dto.amount.setScale(2, RoundingMode.HALF_UP);
        if (amount.compareTo(outstanding) > 0) {
            throw new BadRequestException("Payment of " + amount + " is more than the outstanding amount of "
                    + outstanding);
        }

        User recordedBy = userRepo.findById(user.userId())
                .orElseThrow(() -> new NotFoundException("User not found"));
        LocalDateTime now = LocalDateTime.now();

        Payment payment = new Payment();
        payment.order = order;
        payment.recordedBy = recordedBy;
        payment.amount = amount;
        payment.paymentMethod = dto.paymentMethod;
        payment.transactionReference = TextUtil.clean(dto.transactionReference);
        payment.paymentTime = now;
        payment.createdAt = now;
        payment = paymentRepo.save(payment);

        BigDecimal paidAfter = paidBefore.add(amount);
        String oldStatus = order.paymentStatus;
        String newStatus = paidAfter.compareTo(order.totalAmount) >= 0
                ? PaymentStatus.PAID
                : PaymentStatus.PARTIALLY_PAID;
        order.paymentStatus = newStatus;
        orderRepo.save(order);

        // Fully paid = the order is complete, so the table can be used again.
        if (PaymentStatus.PAID.equals(newStatus)) {
            tableService.releaseTableIfFree(order.diningTable.tableId);
        }

        eventService.record(order, user.userId(), EventType.PAYMENT_RECORDED, oldStatus, newStatus,
                "Recorded " + dto.paymentMethod + " payment of " + amount
                        + ". Outstanding: " + order.totalAmount.subtract(paidAfter));
        return DtoMapper.toPaymentDto(payment);
    }

    @Transactional(readOnly = true)
    public List<PaymentResponseDto> listPayments(Long orderId, AuthUser user) {
        Order order = accessService.getOrder(orderId);
        accessService.requireManagerOrWaiterWithAccess(order, user);
        return paymentRepo.findByOrder_OrderIdOrderByPaymentTimeAsc(orderId).stream()
                .map(DtoMapper::toPaymentDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public PaymentResponseDto getPayment(Long paymentId, AuthUser user) {
        Payment payment = paymentRepo.findById(paymentId)
                .orElseThrow(() -> new NotFoundException("Payment not found with id " + paymentId));
        accessService.requireManagerOrWaiterWithAccess(payment.order, user);
        return DtoMapper.toPaymentDto(payment);
    }
}
