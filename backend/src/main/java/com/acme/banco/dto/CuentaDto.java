package com.acme.banco.dto;

import com.acme.banco.domain.TipoCuenta;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.UUID;

public record CuentaDto(
    Long id,
    @NotBlank String numeroCuenta,
    @NotNull TipoCuenta tipoCuenta,
    @NotNull @DecimalMin("0.00") BigDecimal saldoInicial,
    @NotNull Boolean estado,
    @NotNull UUID clienteId,
    String clienteNombre) {}
