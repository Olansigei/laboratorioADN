package com.laboratorioadn.api.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
public class PacienteResponse {
    private UUID id;
    private String codigo;
    private String nombreCompleto;
    private LocalDate fechaNacimiento;
    private String sexo;
    private String telefono;
    private String email;
    private String notas;
    private LocalDate fechaRegistro;
    private long totalEstudios; // se calcula, no se guarda en la tabla
}