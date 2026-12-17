package com.hengthay.ecommercebackendspring.dashboard;

import com.hengthay.ecommercebackendspring.config.ErrorDto;
import com.hengthay.ecommercebackendspring.orders.PaymentStatus;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@AllArgsConstructor
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {
    private final DashboardService dashboardService;

    @GetMapping("/summary")
    public ResponseEntity<DashboardSummaryDto> getDashboardSummary() {

        return ResponseEntity.ok(
                dashboardService.getDashboardSummary()
        );
    }

    @GetMapping("/product-income")
    public ResponseEntity<List<MonthlyIncomeDto>> getMonthlyIncomeByProduct(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
    ) {
        // LocalDate formate 2026-07-01
        // if endDate not given select current date
        LocalDate end = (endDate != null) ? endDate : LocalDate.now();

        // if startDate not given select 5 months ago
        LocalDate start = (startDate != null)
                ? startDate
                : end.minusMonths(5).withDayOfMonth(1);

        return ResponseEntity.ok(
                dashboardService.getMonthlyIncomeByProduct(PaymentStatus.PAID, start, end)
        );
    }

    @GetMapping("/category-income")
    public ResponseEntity<List<CategoryIncomeDto>> getIncomeByCategory() {

        return ResponseEntity.ok(
                dashboardService.getIncomeByCategory(PaymentStatus.PAID, PageRequest.of(0, 5))
        );
    }

    @GetMapping("/top-selling-products")
    public ResponseEntity<List<TopProductDto>> getTopSellingProducts() {

        return ResponseEntity.ok(
                dashboardService.getTopSellingProducts(PaymentStatus.PAID, PageRequest.of(0, 5))
        );
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorDto> handleDateException(IllegalArgumentException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(
                        new ErrorDto(
                                404,
                                ex.getMessage(),
                                null,
                                Instant.now()
                        )
                );
    }
}
