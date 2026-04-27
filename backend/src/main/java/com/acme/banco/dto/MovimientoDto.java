package com.acme.banco.dto;

import com.acme.banco.domain.TipoMovimiento;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record MovimientoDto(
    Long id,
    LocalDateTime fecha,
    @NotNull TipoMovimiento tipoMovimiento,
    @NotNull @DecimalMin("0.01") BigDecimal valor,
    BigDecimal saldo,
    @NotNull Long cuentaId,
    String numeroCuenta,
    String clienteNombre) {}
