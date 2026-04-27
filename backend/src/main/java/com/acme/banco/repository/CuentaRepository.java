package com.acme.banco.repository;

import com.acme.banco.domain.Cuenta;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CuentaRepository extends JpaRepository<Cuenta, Long> {
  Optional<Cuenta> findByNumeroCuenta(String numeroCuenta);

  List<Cuenta> findByClienteId(UUID clienteId);
}
