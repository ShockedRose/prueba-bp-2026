package com.acme.banco.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@Table(name = "personas")
@Inheritance(strategy = InheritanceType.JOINED)
public class Persona {
  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  @Column(nullable = false, updatable = false)
  private UUID id;

  @NotBlank
  @Column(nullable = false, length = 120)
  private String nombre;

  @NotNull
  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 20)
  private Genero genero;

  @Min(0)
  private Integer edad;

  @NotBlank
  @Column(nullable = false, unique = true, length = 30)
  private String identificacion;

  @NotBlank
  @Column(nullable = false, length = 200)
  private String direccion;

  @NotBlank
  @Column(nullable = false, length = 30)
  private String telefono;
}
