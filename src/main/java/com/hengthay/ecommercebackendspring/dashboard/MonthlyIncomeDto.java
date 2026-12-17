package com.hengthay.ecommercebackendspring.dashboard;

import java.math.BigDecimal;

public record MonthlyIncomeDto(
        int year,
        int month,
        BigDecimal totalIncome
) {
}
