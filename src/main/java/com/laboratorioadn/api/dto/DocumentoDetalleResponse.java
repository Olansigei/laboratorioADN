package com.laboratorioadn.api.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
public class DocumentoDetalleResponse {
    private UUID id;
    private String nombreArchivo;
    private Long tamanoBytes;
    private OffsetDateTime createdAt;

    private UUID estudioId;
    private String tipoEstudioNombre;
    private LocalDate fechaEstudio;

    private UUID pacienteId;
    private String pacienteNombreCompleto;
    private String pacienteCodigo;
}