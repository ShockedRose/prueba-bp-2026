package com.acme.banco.service;

import com.acme.banco.domain.Cliente;
import com.acme.banco.domain.Genero;
import com.acme.banco.dto.ClienteDto;
import com.acme.banco.exception.ResourceNotFoundException;
import com.acme.banco.repository.ClienteRepository;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ClienteService {
  private final ClienteRepository repository;

  public ClienteService(ClienteRepository repository) {
    this.repository = repository;
  }

  @Transactional(readOnly = true)
  public List<ClienteDto> findAll() {
    return repository.findAll().stream().map(this::toDto).toList();
  }

  @Transactional(readOnly = true)
  public ClienteDto findById(UUID clienteId) {
    return toDto(get(clienteId));
  }

  public ClienteDto create(ClienteDto dto) {
    Cliente c = new Cliente();
    apply(c, dto);
    return toDto(repository.save(c));
  }

  public ClienteDto update(UUID clienteId, ClienteDto dto) {
    Cliente c = get(clienteId);
    apply(c, dto);
    return toDto(c);
  }

  public ClienteDto patch(UUID clienteId, Map<String, Object> f) {
    Cliente c = get(clienteId);
    f.forEach(
        (k, v) -> {
          if (v == null) return;
          switch (k) {
            case "nombre" -> c.setNombre(v.toString());
            case "genero" -> c.setGenero(Genero.valueOf(v.toString()));
            case "edad" -> c.setEdad(Integer.valueOf(v.toString()));
            case "identificacion" -> c.setIdentificacion(v.toString());
            case "direccion" -> c.setDireccion(v.toString());
            case "telefono" -> c.setTelefono(v.toString());
            case "contrasena" -> c.setContrasena(v.toString());
            case "estado" -> c.setEstado(Boolean.valueOf(v.toString()));
            default -> {}
          }
        });
    return toDto(c);
  }

  public void delete(UUID clienteId) {
    repository.delete(get(clienteId));
  }

  public Cliente get(UUID clienteId) {
    return repository
        .findById(clienteId)
        .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado"));
  }

  private void apply(Cliente c, ClienteDto d) {
    c.setNombre(d.nombre());
    c.setGenero(d.genero());
    c.setEdad(d.edad());
    c.setIdentificacion(d.identificacion());
    c.setDireccion(d.direccion());
    c.setTelefono(d.telefono());
    c.setContrasena(d.contrasena());
    c.setEstado(d.estado());
  }

  private ClienteDto toDto(Cliente c) {
    return new ClienteDto(
        c.getId(),
        c.getNombre(),
        c.getGenero(),
        c.getEdad(),
        c.getIdentificacion(),
        c.getDireccion(),
        c.getTelefono(),
        c.getContrasena(),
        c.getEstado());
  }
}
