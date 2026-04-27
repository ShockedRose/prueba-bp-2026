package com.acme.banco.service;

import com.acme.banco.domain.*;
import com.acme.banco.dto.CuentaDto;
import com.acme.banco.exception.ResourceNotFoundException;
import com.acme.banco.repository.CuentaRepository;
import java.math.BigDecimal;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CuentaService {
  private final CuentaRepository repository;
  private final ClienteService clienteService;

  public CuentaService(CuentaRepository repository, ClienteService clienteService) {
    this.repository = repository;
    this.clienteService = clienteService;
  }

  @Transactional(readOnly = true)
  public List<CuentaDto> findAll() {
    return repository.findAll().stream().map(this::toDto).toList();
  }

  @Transactional(readOnly = true)
  public CuentaDto findById(Long id) {
    return toDto(get(id));
  }

  public CuentaDto create(CuentaDto dto) {
    Cuenta c = new Cuenta();
    apply(c, dto);
    return toDto(repository.save(c));
  }

  public CuentaDto update(Long id, CuentaDto dto) {
    Cuenta c = get(id);
    apply(c, dto);
    return toDto(c);
  }

  public CuentaDto patch(Long id, Map<String, Object> f) {
    Cuenta c = get(id);
    f.forEach(
        (k, v) -> {
          if (v == null) return;
          switch (k) {
            case "numeroCuenta" -> c.setNumeroCuenta(v.toString());
            case "tipoCuenta" -> c.setTipoCuenta(TipoCuenta.valueOf(v.toString()));
            case "saldoInicial" -> c.setSaldoInicial(new BigDecimal(v.toString()));
            case "estado" -> c.setEstado(Boolean.valueOf(v.toString()));
            case "clienteId" -> c.setCliente(clienteService.get(UUID.fromString(v.toString())));
            default -> {}
          }
        });
    return toDto(c);
  }

  public void delete(Long id) {
    repository.delete(get(id));
  }

  public Cuenta get(Long id) {
    return repository
        .findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Cuenta no encontrada"));
  }

  private void apply(Cuenta c, CuentaDto d) {
    c.setNumeroCuenta(d.numeroCuenta());
    c.setTipoCuenta(d.tipoCuenta());
    c.setSaldoInicial(d.saldoInicial());
    c.setEstado(d.estado());
    c.setCliente(clienteService.get(d.clienteId()));
  }

  CuentaDto toDto(Cuenta c) {
    return new CuentaDto(
        c.getId(),
        c.getNumeroCuenta(),
        c.getTipoCuenta(),
        c.getSaldoInicial(),
        c.getEstado(),
        c.getCliente().getId(),
        c.getCliente().getNombre());
  }
}
