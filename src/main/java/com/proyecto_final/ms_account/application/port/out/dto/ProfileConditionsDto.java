package com.proyecto_final.ms_account.application.port.out.dto;

import java.math.BigDecimal;

/**
 * Condiciones del perfil del cliente que ms-catalog expone (solo lo que ms-account necesita).
 */
public record ProfileConditionsDto(
        boolean isCreditCardRequired,
        BigDecimal minimumDailyAverageBalance,
        boolean isMaintenanceFeeExempt
) {
}
