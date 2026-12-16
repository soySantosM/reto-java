package com.banco.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * valor: positivo = depósito, negativo = retiro.
 * tipoMovimiento (opcional): "Deposito" o "Retiro"; si viene, define el signo del valor.
 * fecha (opcional): si no se envía se usa la fecha/hora actual.
 */
public record MovimientoRequest(
        @NotBlank String numeroCuenta,
        @NotNull BigDecimal valor,
        String tipoMovimiento,
        LocalDateTime fecha) {
}
