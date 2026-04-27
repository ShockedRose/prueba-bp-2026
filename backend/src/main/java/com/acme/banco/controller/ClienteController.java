package com.acme.banco.controller;

import com.acme.banco.dto.ClienteDto;
import com.acme.banco.service.ClienteService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/clientes")
public class ClienteController {
  private final ClienteService service;

  public ClienteController(ClienteService service) {
    this.service = service;
  }

  @GetMapping
  public List<ClienteDto> findAll() {
    return service.findAll();
  }

  @GetMapping("/{clienteId}")
  public ClienteDto findById(@PathVariable UUID clienteId) {
    return service.findById(clienteId);
  }

  @PostMapping
  public ResponseEntity<ClienteDto> create(@Valid @RequestBody ClienteDto dto) {
    ClienteDto created = service.create(dto);
    return ResponseEntity.created(URI.create("/api/clientes/" + created.clienteId())).body(created);
  }

  @PutMapping("/{clienteId}")
  public ClienteDto update(@PathVariable UUID clienteId, @Valid @RequestBody ClienteDto dto) {
    return service.update(clienteId, dto);
  }

  @PatchMapping("/{clienteId}")
  public ClienteDto patch(@PathVariable UUID clienteId, @RequestBody Map<String, Object> fields) {
    return service.patch(clienteId, fields);
  }

  @DeleteMapping("/{clienteId}")
  public ResponseEntity<Void> delete(@PathVariable UUID clienteId) {
    service.delete(clienteId);
    return ResponseEntity.noContent().build();
  }
}
