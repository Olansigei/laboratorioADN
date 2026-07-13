package com.laboratorioadn.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PastOrPresent;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class PacienteRequest {

    @NotBlank(message = "El nombre completo es obligatorio")
    private String nombreCompleto;

    @PastOrPresent(message = "La fecha de nacimiento no puede ser futura")
    private LocalDate fechaNacimiento;

    @Pattern(regexp = "^$|^(M|F|OTRO)$", message = "El sexo debe ser M, F u OTRO")
    private String sexo;

    @Pattern(regexp = "^$|^\\d{10}$", message = "El telefono debe tener exactamente 10 digitos numericos")
    private String telefono;

    @Email(message = "El email no tiene un formato valido")
    private String email;

    private String notas;
}