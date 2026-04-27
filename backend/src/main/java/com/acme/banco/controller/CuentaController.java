package com.acme.banco.controller;

import com.acme.banco.dto.CuentaDto;
import com.acme.banco.service.CuentaService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/cuentas")
public class CuentaController {
  private final CuentaService service;

  public CuentaController(CuentaService service) {
    this.service = service;
  }

  @GetMapping
  public List<CuentaDto> findAll() {
    return service.findAll();
  }

  @GetMapping("/{id}")
  public CuentaDto findById(@PathVariable Long id) {
    return service.findById(id);
  }

  @PostMapping
  public ResponseEntity<CuentaDto> create(@Valid @RequestBody CuentaDto dto) {
    CuentaDto created = service.create(dto);
    return ResponseEntity.created(URI.create("/api/cuentas/" + created.id())).body(created);
  }

  @PutMapping("/{id}")
  public CuentaDto update(@PathVariable Long id, @Valid @RequestBody CuentaDto dto) {
    return service.update(id, dto);
  }

  @PatchMapping("/{id}")
  public CuentaDto patch(@PathVariable Long id, @RequestBody Map<String, Object> fields) {
    return service.patch(id, fields);
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable Long id) {
    service.delete(id);
    return ResponseEntity.noContent().build();
  }
}
