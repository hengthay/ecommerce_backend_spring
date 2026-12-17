package com.hengthay.ecommercebackendspring.dashboard;

import java.math.BigDecimal;

public record DashboardSummaryDto(
        BigDecimal totalIncome,
        Long paidOrders,
        Long unpaidOrders,
        BigDecimal averageOrderValue,
        Long unitsSold
) {
}


// API Response Simple
//{
//        "totalIncome": 12500.00,
//        "paidOrders": 125,
//        "unpaidOrders": 18,
//        "averageOrderValue": 100.00,
//        "unitsSold": 340
//}