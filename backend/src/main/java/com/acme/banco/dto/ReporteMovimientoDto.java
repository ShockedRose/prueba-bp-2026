package com.acme.banco.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ReporteMovimientoDto(
    LocalDateTime fecha,
    String cliente,
    String numeroCuenta,
    String tipo,
    BigDecimal saldoInicial,
    Boolean estado,
    BigDecimal movimiento,
    BigDecimal saldoDisponible) {}
