package com.hengthay.ecommercebackendspring.dashboard;

import com.hengthay.ecommercebackendspring.orders.OrderRepository;
import com.hengthay.ecommercebackendspring.orders.PaymentStatus;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
@Transactional
public class DashboardService {
    private final OrderRepository orderRepository;

    public DashboardSummaryDto getDashboardSummary() {

        // Total income
        BigDecimal totalIncome =
                orderRepository.getTotalIncome(PaymentStatus.PAID);

        // Paid orders
        Long paidOrders =
                orderRepository.countPaidOrders(PaymentStatus.PAID);

        // Unpaid orders
        Long unpaidOrders =
                orderRepository.countUnpaidOrders(PaymentStatus.UNPAID);

        // Average order value
        BigDecimal averageOrderValue = BigDecimal.ZERO;

        if (paidOrders > 0) {
            averageOrderValue = totalIncome.divide(
                    BigDecimal.valueOf(paidOrders),
                    2,
                    RoundingMode.HALF_UP
            );
        }

        // 5. Total units sold
        Long unitsSold =
                orderRepository.getTotalUnitsSold(PaymentStatus.PAID);

        return new DashboardSummaryDto(
                totalIncome,
                paidOrders,
                unpaidOrders,
                averageOrderValue,
                unitsSold
        );
    }

    public List<MonthlyIncomeDto> getMonthlyIncomeByProduct(
            PaymentStatus status,
            LocalDate startDate,
            LocalDate endDate
    ) {
        // check if start date was selected greater than end date throw error
        if(startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("startDate must not be after endDate");
        }

        // Convert LocalDate (date only) to LocalDateTime (date + time) to match Order.createdAt
        LocalDateTime startDateTime = startDate.withDayOfMonth(1).atStartOfDay();
        LocalDateTime endDateTime = endDate.plusDays(1).atStartOfDay();

        // Fetch raw monthly totals from DB (GROUP BY skips months with 0 sales)
        List<MonthlyIncomeDto> rawResults =
                orderRepository.getMonthlyIncomeByProduct(status, startDateTime, endDateTime);

        // Convert list to a Map<YearMonth, BigDecimal> for fast lookup by year + month (e.g., 2026-07 -> 5400)
        // Using YearMonth avoids collisions between same months in different years (e.g., 2025-07 vs 2026-07)
        Map<YearMonth, BigDecimal> incomeMap = rawResults.stream()
                .collect(Collectors.toMap(
                        dto -> YearMonth.of(dto.year(), dto.month()),
                        MonthlyIncomeDto::totalIncome
                ));

        // Walk through every month in the range and fill missing months with 0 so the chart shows all bars
        List<MonthlyIncomeDto> result = new ArrayList<>();
        YearMonth current = YearMonth.from(startDate);
        YearMonth last = YearMonth.from(endDate);

        while (!current.isAfter(last)) {
            result.add(new MonthlyIncomeDto(
                    current.getYear(),
                    current.getMonthValue(),
                    incomeMap.getOrDefault(current, BigDecimal.ZERO)
            ));
            // Automatically handles year rollover (e.g., 2026-12 -> 2027-01)
            current = current.plusMonths(1);
        }

        return result;
    }

    public List<CategoryIncomeDto> getIncomeByCategory(
            PaymentStatus status,
            Pageable pageable
    ) {
        return orderRepository.getIncomeByCategory(status, pageable);
    }

    public List<TopProductDto> getTopSellingProducts(
            PaymentStatus status,
            Pageable pageable
    ) {
        return orderRepository.getTopSellingProducts(status, pageable);
    }
}
