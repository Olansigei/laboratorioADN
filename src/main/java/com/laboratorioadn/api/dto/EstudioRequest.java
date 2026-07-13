package com.laboratorioadn.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class EstudioRequest {

    @NotBlank(message = "El nombre del tipo de estudio es obligatorio")
    private String tipoEstudioNombre; // texto libre, ej. "Prueba de Embarazo"

    @NotNull(message = "La fecha del estudio es obligatoria")
    private LocalDate fechaEstudio;
}