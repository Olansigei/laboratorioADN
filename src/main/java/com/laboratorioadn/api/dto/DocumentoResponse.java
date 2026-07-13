package com.laboratorioadn.api.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
public class DocumentoResponse {
    private UUID id;
    private UUID estudioId;
    private String nombreArchivo;
    private Long tamanoBytes;
    private OffsetDateTime createdAt;
}