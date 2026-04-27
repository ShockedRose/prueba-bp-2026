package com.acme.banco.dto;

import com.acme.banco.domain.Genero;
import jakarta.validation.constraints.*;
import java.util.UUID;

public record ClienteDto(
    UUID clienteId,
    @NotBlank String nombre,
    @NotNull Genero genero,
    @Min(0) Integer edad,
    @NotBlank String identificacion,
    @NotBlank String direccion,
    @NotBlank String telefono,
    @NotBlank String contrasena,
    @NotNull Boolean estado) {}
