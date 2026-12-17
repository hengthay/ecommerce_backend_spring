package com.hengthay.ecommercebackendspring.dashboard;

import java.math.BigDecimal;

public record CategoryIncomeDto(
        String categoryName,
        BigDecimal totalIncome
) {
}
