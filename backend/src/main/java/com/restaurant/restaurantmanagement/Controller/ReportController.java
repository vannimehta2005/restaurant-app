package com.restaurant.restaurantmanagement.Controller;

import com.restaurant.restaurantmanagement.DTO.report.OrderReportDto;
import com.restaurant.restaurantmanagement.DTO.report.PaymentReportDto;
import com.restaurant.restaurantmanagement.DTO.report.SalesReportDto;
import com.restaurant.restaurantmanagement.DTO.report.TopSellingItemDto;
import com.restaurant.restaurantmanagement.Service.ReportService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

/** J. Reports - MANAGER only. Dates look like 2026-12-01 (both ends included). Default: last 30 days. */
@RestController
@RequestMapping("/api/reports")
@PreAuthorize("hasRole('MANAGER')")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/sales")
    public SalesReportDto sales(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return reportService.salesReport(from, to);
    }

    @GetMapping("/orders")
    public OrderReportDto orders(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return reportService.orderReport(from, to);
    }

    @GetMapping("/payments")
    public PaymentReportDto payments(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return reportService.paymentReport(from, to);
    }

    @GetMapping("/top-selling-items")
    public List<TopSellingItemDto> topSellingItems(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(defaultValue = "10") int limit) {
        return reportService.topSellingItems(from, to, limit);
    }
}
