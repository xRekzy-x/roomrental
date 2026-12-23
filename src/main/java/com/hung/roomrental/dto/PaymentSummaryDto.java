package com.hung.roomrental.dto;

import java.math.BigDecimal;

public record PaymentSummaryDto(
        BigDecimal totalRevenue,
        long totalCount
) {
}
