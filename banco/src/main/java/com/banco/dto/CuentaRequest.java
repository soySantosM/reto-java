package com.banco.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record CuentaRequest(
        @NotBlank String numeroCuenta,
        @NotBlank String tipoCuenta,
        @NotNull @DecimalMin("0.00") BigDecimal saldoInicial,
        Boolean estado,
        @NotBlank String clienteId) {
}
