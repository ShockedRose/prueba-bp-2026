package com.acme.banco.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@Table(name = "movimientos")
public class Movimiento {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @NotNull
  @Column(nullable = false)
  private LocalDateTime fecha;

  @NotNull
  @Enumerated(EnumType.STRING)
  @Column(name = "tipo_movimiento", nullable = false, length = 20)
  private TipoMovimiento tipoMovimiento;

  @NotNull
  @Column(nullable = false, precision = 14, scale = 2)
  private BigDecimal valor;

  @NotNull
  @Column(nullable = false, precision = 14, scale = 2)
  private BigDecimal saldo;

  @NotNull
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "cuenta_id", nullable = false)
  private Cuenta cuenta;
}
