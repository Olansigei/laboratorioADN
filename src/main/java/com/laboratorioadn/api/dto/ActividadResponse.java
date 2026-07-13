package com.laboratorioadn.api.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
public class ActividadResponse {
    private UUID id;
    private String accion;
    private String descripcion;
    private OffsetDateTime createdAt;
}