package com.acme.banco.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@Table(name = "clientes")
@PrimaryKeyJoinColumn(name = "cliente_id")
public class Cliente extends Persona {
  @NotBlank
  @Column(nullable = false, length = 120)
  private String contrasena;

  @NotNull
  @Column(nullable = false)
  private Boolean estado = Boolean.TRUE;
}
