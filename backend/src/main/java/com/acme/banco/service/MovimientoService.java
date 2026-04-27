package com.acme.banco.service;

import com.acme.banco.domain.*;
import com.acme.banco.dto.MovimientoDto;
import com.acme.banco.exception.*;
import com.acme.banco.repository.MovimientoRepository;
import com.acme.banco.service.movement.MovementStrategy;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class MovimientoService {
  private final MovimientoRepository repository;
  private final CuentaService cuentaService;
  private final Map<TipoMovimiento, MovementStrategy> strategies;
  private final BigDecimal dailyDebitLimit;

  public MovimientoService(
      MovimientoRepository repository,
      CuentaService cuentaService,
      List<MovementStrategy> strategies,
      @Value("${app.daily-debit-limit:1000}") BigDecimal dailyDebitLimit) {
    this.repository = repository;
    this.cuentaService = cuentaService;
    this.strategies =
        strategies.stream().collect(Collectors.toMap(MovementStrategy::type, Function.identity()));
    this.dailyDebitLimit = dailyDebitLimit;
  }

  @Transactional(readOnly = true)
  public List<MovimientoDto> findAll() {
    return repository.findAll().stream().map(this::toDto).toList();
  }

  @Transactional(readOnly = true)
  public MovimientoDto findById(Long id) {
    return toDto(get(id));
  }

  public MovimientoDto create(MovimientoDto dto) {
    Cuenta cuenta = cuentaService.get(dto.cuentaId());
    MovementStrategy strategy = strategies.get(dto.tipoMovimiento());
    BigDecimal current = currentBalance(cuenta);
    LocalDate date = dto.fecha() == null ? LocalDate.now() : dto.fecha().toLocalDate();
    if (dto.tipoMovimiento() == TipoMovimiento.DEBITO)
      validateDailyLimit(cuenta.getId(), dto.valor().abs(), date);
    Movimiento m = new Movimiento();
    m.setCuenta(cuenta);
    m.setFecha(dto.fecha() == null ? LocalDateTime.now() : dto.fecha());
    m.setTipoMovimiento(dto.tipoMovimiento());
    m.setValor(strategy.normalize(dto.valor()));
    m.setSaldo(strategy.calculate(cuenta, current, dto.valor()));
    return toDto(repository.save(m));
  }

  public MovimientoDto update(Long id, MovimientoDto dto) {
    repository.delete(get(id));
    repository.flush();
    return create(dto);
  }

  public MovimientoDto patch(Long id, Map<String, Object> f) {
    Movimiento e = get(id);
    MovimientoDto d = toDto(e);
    return update(
        id,
        new MovimientoDto(
            d.id(),
            f.containsKey("fecha") ? LocalDateTime.parse(f.get("fecha").toString()) : d.fecha(),
            f.containsKey("tipoMovimiento")
                ? TipoMovimiento.valueOf(f.get("tipoMovimiento").toString())
                : d.tipoMovimiento(),
            f.containsKey("valor") ? new BigDecimal(f.get("valor").toString()) : d.valor().abs(),
            null,
            f.containsKey("cuentaId") ? Long.valueOf(f.get("cuentaId").toString()) : d.cuentaId(),
            d.numeroCuenta(),
            d.clienteNombre()));
  }

  public void delete(Long id) {
    repository.delete(get(id));
  }

  Movimiento get(Long id) {
    return repository
        .findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Movimiento no encontrado"));
  }

  BigDecimal currentBalance(Cuenta cuenta) {
    return repository.findLatestByCuenta(cuenta.getId()).stream()
        .findFirst()
        .map(Movimiento::getSaldo)
        .orElse(cuenta.getSaldoInicial());
  }

  private void validateDailyLimit(Long cuentaId, BigDecimal debit, LocalDate date) {
    BigDecimal used =
        repository.sumDailyDebit(
            cuentaId, TipoMovimiento.DEBITO, date.atStartOfDay(), date.atTime(LocalTime.MAX));
    if (used.add(debit).compareTo(dailyDebitLimit) > 0)
      throw new BusinessException("Cupo diario excedido");
  }

  private MovimientoDto toDto(Movimiento m) {
    return new MovimientoDto(
        m.getId(),
        m.getFecha(),
        m.getTipoMovimiento(),
        m.getValor(),
        m.getSaldo(),
        m.getCuenta().getId(),
        m.getCuenta().getNumeroCuenta(),
        m.getCuenta().getCliente().getNombre());
  }
}
