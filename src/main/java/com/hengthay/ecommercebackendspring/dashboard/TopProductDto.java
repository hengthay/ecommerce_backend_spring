package com.hengthay.ecommercebackendspring.dashboard;

import java.math.BigDecimal;

public record TopProductDto(
        Long productId,
        String title,
        String categoryName,
        BigDecimal unitPrice,
        Long unitsSold,
        Integer stockLeft,
        BigDecimal totalIncome
) {
}
