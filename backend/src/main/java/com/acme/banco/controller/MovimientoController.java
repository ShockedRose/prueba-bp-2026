package com.acme.banco.controller;

import com.acme.banco.dto.MovimientoDto;
import com.acme.banco.service.MovimientoService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/movimientos")
public class MovimientoController {
  private final MovimientoService service;

  public MovimientoController(MovimientoService service) {
    this.service = service;
  }

  @GetMapping
  public List<MovimientoDto> findAll() {
    return service.findAll();
  }

  @GetMapping("/{id}")
  public MovimientoDto findById(@PathVariable Long id) {
    return service.findById(id);
  }

  @PostMapping
  public ResponseEntity<MovimientoDto> create(@Valid @RequestBody MovimientoDto dto) {
    MovimientoDto created = service.create(dto);
    return ResponseEntity.created(URI.create("/api/movimientos/" + created.id())).body(created);
  }

  @PutMapping("/{id}")
  public MovimientoDto update(@PathVariable Long id, @Valid @RequestBody MovimientoDto dto) {
    return service.update(id, dto);
  }

  @PatchMapping("/{id}")
  public MovimientoDto patch(@PathVariable Long id, @RequestBody Map<String, Object> fields) {
    return service.patch(id, fields);
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable Long id) {
    service.delete(id);
    return ResponseEntity.noContent().build();
  }
}
