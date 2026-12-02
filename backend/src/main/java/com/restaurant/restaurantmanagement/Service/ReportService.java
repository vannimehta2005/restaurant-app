package com.restaurant.restaurantmanagement.Service;

import com.restaurant.restaurantmanagement.DTO.report.*;
import com.restaurant.restaurantmanagement.Exceptions.BadRequestException;
import com.restaurant.restaurantmanagement.Model.Order;
import com.restaurant.restaurantmanagement.Model.OrderItem;
import com.restaurant.restaurantmanagement.Model.Payment;
import com.restaurant.restaurantmanagement.Repo.IOrderItemRepo;
import com.restaurant.restaurantmanagement.Repo.IOrderRepo;
import com.restaurant.restaurantmanagement.Repo.IPaymentRepo;
import com.restaurant.restaurantmanagement.Util.AppConstants.ItemStatus;
import com.restaurant.restaurantmanagement.Util.AppConstants.OrderStatus;
import com.restaurant.restaurantmanagement.Util.AppConstants.PaymentMethod;
import com.restaurant.restaurantmanagement.Util.AppConstants.PaymentStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;

/**
 * Manager reports. All of them take an optional date range (from / to, both inclusive).
 * Default range: the last 30 days up to today.
 *
 * The numbers are added up in Java after loading the rows for the range. That keeps the code
 * simple and is fine for the size of one restaurant; for very large data you would move the
 * sums into SQL queries.
 */
@Service
public class ReportService {

    private static final int MAX_RANGE_DAYS = 366;

    private final IOrderRepo orderRepo;
    private final IOrderItemRepo orderItemRepo;
    private final IPaymentRepo paymentRepo;

    public ReportService(IOrderRepo orderRepo, IOrderItemRepo orderItemRepo, IPaymentRepo paymentRepo) {
        this.orderRepo = orderRepo;
        this.orderItemRepo = orderItemRepo;
        this.paymentRepo = paymentRepo;
    }

    /** Sales = SERVED orders, counted on the day they were served. */
    @Transactional(readOnly = true)
    public SalesReportDto salesReport(LocalDate from, LocalDate to) {
        Range range = resolveRange(from, to);
        List<Order> orders = orderRepo.findByOrderStatusAndServedAtBetween(
                OrderStatus.SERVED, range.start(), range.end());

        BigDecimal totalSales = BigDecimal.ZERO;
        Map<LocalDate, long[]> orderCountByDay = new TreeMap<>();
        Map<LocalDate, BigDecimal> salesByDay = new TreeMap<>();
        for (Order order : orders) {
            totalSales = totalSales.add(order.totalAmount);
            LocalDate day = order.servedAt.toLocalDate();
            orderCountByDay.computeIfAbsent(day, d -> new long[1])[0]++;
            salesByDay.merge(day, order.totalAmount, BigDecimal::add);
        }

        List<DailySalesDto> daily = salesByDay.entrySet().stream()
                .map(entry -> new DailySalesDto(entry.getKey(), orderCountByDay.get(entry.getKey())[0],
                        entry.getValue().setScale(2, RoundingMode.HALF_UP)))
                .toList();

        SalesReportDto report = new SalesReportDto();
        report.from = range.from();
        report.to = range.to();
        report.totalOrders = orders.size();
        report.totalSales = totalSales.setScale(2, RoundingMode.HALF_UP);
        report.averageOrderValue = orders.isEmpty()
                ? BigDecimal.ZERO.setScale(2)
                : totalSales.divide(BigDecimal.valueOf(orders.size()), 2, RoundingMode.HALF_UP);
        report.dailySales = daily;
        return report;
    }

    /** Orders placed in the range, counted by order status and by payment status. */
    @Transactional(readOnly = true)
    public OrderReportDto orderReport(LocalDate from, LocalDate to) {
        Range range = resolveRange(from, to);
        List<Order> orders = orderRepo.findByPlacedAtBetween(range.start(), range.end());

        Map<String, Long> byStatus = new LinkedHashMap<>();
        for (String status : List.of(OrderStatus.PLACED, OrderStatus.ACCEPTED, OrderStatus.PREPARING,
                OrderStatus.READY, OrderStatus.SERVED, OrderStatus.CANCELLED)) {
            byStatus.put(status, 0L);
        }
        Map<String, Long> byPaymentStatus = new LinkedHashMap<>();
        for (String status : List.of(PaymentStatus.UNPAID, PaymentStatus.PARTIALLY_PAID, PaymentStatus.PAID)) {
            byPaymentStatus.put(status, 0L);
        }

        for (Order order : orders) {
            byStatus.merge(order.orderStatus, 1L, Long::sum);
            if (!OrderStatus.CANCELLED.equals(order.orderStatus)) {
                byPaymentStatus.merge(order.paymentStatus, 1L, Long::sum);
            }
        }

        OrderReportDto report = new OrderReportDto();
        report.from = range.from();
        report.to = range.to();
        report.totalOrders = orders.size();
        report.ordersByStatus = byStatus;
        report.ordersByPaymentStatus = byPaymentStatus;
        return report;
    }

    /** Money actually collected in the range, by payment time, split by payment method. */
    @Transactional(readOnly = true)
    public PaymentReportDto paymentReport(LocalDate from, LocalDate to) {
        Range range = resolveRange(from, to);
        List<Payment> payments = paymentRepo.findByPaymentTimeBetween(range.start(), range.end());

        Map<String, long[]> countByMethod = new LinkedHashMap<>();
        Map<String, BigDecimal> totalByMethod = new LinkedHashMap<>();
        for (String method : List.of(PaymentMethod.CASH, PaymentMethod.UPI, PaymentMethod.CARD,
                PaymentMethod.OTHER)) {
            countByMethod.put(method, new long[1]);
            totalByMethod.put(method, BigDecimal.ZERO);
        }

        BigDecimal totalCollected = BigDecimal.ZERO;
        for (Payment payment : payments) {
            totalCollected = totalCollected.add(payment.amount);
            countByMethod.computeIfAbsent(payment.paymentMethod, m -> new long[1])[0]++;
            totalByMethod.merge(payment.paymentMethod, payment.amount, BigDecimal::add);
        }

        List<PaymentMethodSummaryDto> byMethod = totalByMethod.entrySet().stream()
                .map(entry -> new PaymentMethodSummaryDto(entry.getKey(), countByMethod.get(entry.getKey())[0],
                        entry.getValue().setScale(2, RoundingMode.HALF_UP)))
                .toList();

        PaymentReportDto report = new PaymentReportDto();
        report.from = range.from();
        report.to = range.to();
        report.paymentCount = payments.size();
        report.totalCollected = totalCollected.setScale(2, RoundingMode.HALF_UP);
        report.byMethod = byMethod;
        return report;
    }

    /** Best-selling menu items by quantity: ACTIVE items of orders placed in the range, cancelled orders left out. */
    @Transactional(readOnly = true)
    public List<TopSellingItemDto> topSellingItems(LocalDate from, LocalDate to, int limit) {
        if (limit < 1 || limit > 100) {
            throw new BadRequestException("limit must be between 1 and 100");
        }
        Range range = resolveRange(from, to);
        List<OrderItem> items = orderItemRepo.findByItemStatusAndOrder_PlacedAtBetween(
                ItemStatus.ACTIVE, range.start(), range.end());

        Map<Long, TopSellingItemDto> byMenuItem = new LinkedHashMap<>();
        for (OrderItem item : items) {
            if (OrderStatus.CANCELLED.equals(item.order.orderStatus)) {
                continue;
            }
            TopSellingItemDto row = byMenuItem.computeIfAbsent(item.menuItem.itemId,
                    id -> new TopSellingItemDto(id, item.menuItem.itemName, 0L, BigDecimal.ZERO));
            row.quantitySold += item.quantity;
            row.revenue = row.revenue.add(item.itemTotal);
        }

        return byMenuItem.values().stream()
                .sorted(Comparator.comparingLong((TopSellingItemDto row) -> row.quantitySold).reversed()
                        .thenComparing(row -> row.revenue, Comparator.reverseOrder()))
                .limit(limit)
                .toList();
    }

    // ---------- date range ----------

    private record Range(LocalDate from, LocalDate to, LocalDateTime start, LocalDateTime end) {
    }

    private Range resolveRange(LocalDate from, LocalDate to) {
        LocalDate toDate = to != null ? to : LocalDate.now();
        LocalDate fromDate = from != null ? from : toDate.minusDays(29);
        if (fromDate.isAfter(toDate)) {
            throw new BadRequestException("'from' must not be after 'to'");
        }
        if (ChronoUnit.DAYS.between(fromDate, toDate) > MAX_RANGE_DAYS) {
            throw new BadRequestException("The date range cannot be longer than " + MAX_RANGE_DAYS + " days");
        }
        // The end is 23:59:59.999999 of the last day (MySQL keeps microseconds, not nanoseconds).
        LocalDateTime start = fromDate.atStartOfDay();
        LocalDateTime end = toDate.plusDays(1).atStartOfDay().minusNanos(1000);
        return new Range(fromDate, toDate, start, end);
    }
}
