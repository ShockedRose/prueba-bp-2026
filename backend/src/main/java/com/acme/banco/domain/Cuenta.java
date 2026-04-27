package com.acme.banco.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@Table(name = "cuentas")
public class Cuenta {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @NotBlank
  @Column(name = "numero_cuenta", nullable = false, unique = true, length = 30)
  private String numeroCuenta;

  @NotNull
  @Enumerated(EnumType.STRING)
  @Column(name = "tipo_cuenta", nullable = false, length = 20)
  private TipoCuenta tipoCuenta;

  @NotNull
  @DecimalMin("0.00")
  @Column(name = "saldo_inicial", nullable = false, precision = 14, scale = 2)
  private BigDecimal saldoInicial;

  @NotNull
  @Column(nullable = false)
  private Boolean estado = Boolean.TRUE;

  @NotNull
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "cliente_id", nullable = false)
  private Cliente cliente;
}
