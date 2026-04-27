package com.acme.banco.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record ReporteResponse(
    UUID clienteId,
    String cliente,
    LocalDate fechaInicio,
    LocalDate fechaFin,
    BigDecimal totalCreditos,
    BigDecimal totalDebitos,
    List<ReporteMovimientoDto> movimientos,
    String pdfBase64) {}
