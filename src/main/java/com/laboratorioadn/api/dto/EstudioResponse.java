package com.laboratorioadn.api.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
public class EstudioResponse {
    private UUID id;
    private UUID pacienteId;
    private UUID tipoEstudioId;
    private String tipoEstudioNombre;
    private LocalDate fechaEstudio;
    private String estado;
    private long totalDocumentos;
}