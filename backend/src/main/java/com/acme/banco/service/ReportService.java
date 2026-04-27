package com.acme.banco.service;

import com.acme.banco.domain.Movimiento;
import com.acme.banco.dto.ReporteMovimientoDto;
import com.acme.banco.dto.ReporteResponse;
import com.acme.banco.exception.ResourceNotFoundException;
import com.acme.banco.repository.ClienteRepository;
import com.acme.banco.repository.MovimientoRepository;
import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

@Service
@Transactional(readOnly = true)
public class ReportService {
  private static final DateTimeFormatter DATE = DateTimeFormatter.ISO_LOCAL_DATE;
  private static final DateTimeFormatter DATE_TIME =
      DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

  private final MovimientoRepository movimientoRepository;
  private final ClienteRepository clienteRepository;
  private final TemplateEngine templateEngine;

  public ReportService(
      MovimientoRepository movimientoRepository,
      ClienteRepository clienteRepository,
      TemplateEngine templateEngine) {
    this.movimientoRepository = movimientoRepository;
    this.clienteRepository = clienteRepository;
    this.templateEngine = templateEngine;
  }

  public ReporteResponse generate(
      UUID clienteId, LocalDate inicio, LocalDate fin, boolean includePdf) {
    String cliente =
        clienteRepository
            .findById(clienteId)
            .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado"))
            .getNombre();
    List<ReporteMovimientoDto> rows =
        movimientoRepository
            .findReportRows(clienteId, inicio.atStartOfDay(), fin.atTime(LocalTime.MAX))
            .stream()
            .map(this::row)
            .toList();
    BigDecimal credits =
        rows.stream()
            .map(ReporteMovimientoDto::movimiento)
            .filter(v -> v.compareTo(BigDecimal.ZERO) > 0)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    BigDecimal debits =
        rows.stream()
            .map(ReporteMovimientoDto::movimiento)
            .filter(v -> v.compareTo(BigDecimal.ZERO) < 0)
            .map(BigDecimal::abs)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    String pdf =
        includePdf
            ? Base64.getEncoder()
                .encodeToString(pdfBytes(cliente, inicio, fin, rows, credits, debits))
            : null;
    return new ReporteResponse(clienteId, cliente, inicio, fin, credits, debits, rows, pdf);
  }

  public byte[] pdf(UUID clienteId, LocalDate inicio, LocalDate fin) {
    ReporteResponse report = generate(clienteId, inicio, fin, false);
    return pdf(report, inicio, fin);
  }

  public byte[] pdf(ReporteResponse report, LocalDate inicio, LocalDate fin) {
    return pdfBytes(
        report.cliente(),
        inicio,
        fin,
        report.movimientos(),
        report.totalCreditos(),
        report.totalDebitos());
  }

  public String filename(ReporteResponse report) {
    return report.movimientos().stream()
        .findFirst()
        .map(row -> "estado-cuenta-%s-%s.pdf".formatted(row.numeroCuenta(), row.tipo()))
        .orElse("estado-cuenta.pdf");
  }

  private ReporteMovimientoDto row(Movimiento movimiento) {
    return new ReporteMovimientoDto(
        movimiento.getFecha(),
        movimiento.getCuenta().getCliente().getNombre(),
        movimiento.getCuenta().getNumeroCuenta(),
        movimiento.getCuenta().getTipoCuenta().name(),
        movimiento.getSaldo().subtract(movimiento.getValor()),
        movimiento.getCuenta().getEstado(),
        movimiento.getValor(),
        movimiento.getSaldo());
  }

  private byte[] pdfBytes(
      String cliente,
      LocalDate start,
      LocalDate end,
      List<ReporteMovimientoDto> rows,
      BigDecimal credits,
      BigDecimal debits) {
    Context context = new Context();
    context.setVariable("cliente", cliente);
    context.setVariable("fechaInicio", DATE.format(start));
    context.setVariable("fechaFin", DATE.format(end));
    context.setVariable("numeroCuenta", accountNumber(rows));
    context.setVariable("tipoCuenta", accountType(rows));
    context.setVariable("saldoDisponible", money(currentBalance(rows)));
    context.setVariable("totalCreditos", money(credits));
    context.setVariable("totalDebitos", money(debits));
    context.setVariable("movimientos", rows.stream().map(this::statementRow).toList());

    String html = templateEngine.process("reportes/estado-cuenta", context);
    try (ByteArrayOutputStream output = new ByteArrayOutputStream()) {
      PdfRendererBuilder builder = new PdfRendererBuilder();
      builder.useFastMode();
      builder.withHtmlContent(html, null);
      builder.toStream(output);
      builder.run();
      return output.toByteArray();
    } catch (IOException e) {
      throw new IllegalStateException("No se pudo generar el PDF del estado de cuenta", e);
    }
  }

  private StatementRow statementRow(ReporteMovimientoDto row) {
    return new StatementRow(
        DATE_TIME.format(row.fecha()),
        row.cliente(),
        row.numeroCuenta(),
        row.tipo(),
        money(row.saldoInicial()),
        money(row.movimiento()),
        money(row.saldoDisponible()));
  }

  private String accountNumber(List<ReporteMovimientoDto> rows) {
    return rows.isEmpty() ? "Sin cuenta" : rows.get(0).numeroCuenta();
  }

  private String accountType(List<ReporteMovimientoDto> rows) {
    return rows.isEmpty() ? "Sin tipo" : rows.get(0).tipo();
  }

  private BigDecimal currentBalance(List<ReporteMovimientoDto> rows) {
    return rows.isEmpty() ? BigDecimal.ZERO : rows.get(rows.size() - 1).saldoDisponible();
  }

  private String money(BigDecimal value) {
    return value.setScale(2, RoundingMode.HALF_UP).toPlainString();
  }

  public record StatementRow(
      String fecha,
      String cliente,
      String numeroCuenta,
      String tipo,
      String saldoInicial,
      String movimiento,
      String saldoDisponible) {}
}
