package com.laboratorioadn.api.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
public class TipoEstudioResponse {
    private UUID id;
    private String nombre;
    private String slug;
}