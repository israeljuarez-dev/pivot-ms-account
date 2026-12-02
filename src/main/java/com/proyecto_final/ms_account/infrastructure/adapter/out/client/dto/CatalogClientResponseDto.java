package com.proyecto_final.ms_account.infrastructure.adapter.out.client.dto;

import java.math.BigDecimal;

public record CatalogClientResponseDto(
        boolean isCreditCardRequired,
        BigDecimal minimumDailyAverageBalance,
        boolean isMaintenanceFeeExempt) {
}
