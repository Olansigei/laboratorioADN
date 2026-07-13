package com.laboratorioadn.api.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "actividad_log")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ActividadLog {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(name = "usuario_id")
    private UUID usuarioId;

    @Column(name = "paciente_id")
    private UUID pacienteId;

    @Column(name = "estudio_id")
    private UUID estudioId;

    @Column(name = "documento_id")
    private UUID documentoId;

    @Column(nullable = false, length = 50)
    private String accion; // PDF_SUBIDO, VISUALIZADO, CARPETA_CREADA, PDF_DESCARGADO, PACIENTE_ACTUALIZADO

    @Column(length = 255)
    private String descripcion;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;
}