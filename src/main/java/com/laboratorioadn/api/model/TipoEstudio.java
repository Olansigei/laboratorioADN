package com.laboratorioadn.api.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.OffsetDateTime;
import java.util.UUID;

// Catalogo DINAMICO de tipos de estudio (= subcarpetas).
// No trae datos precargados, se crea sobre la marcha (find-or-create).
@Entity
@Table(name = "tipos_estudio")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TipoEstudio {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(nullable = false, unique = true, length = 100)
    private String nombre; // lo que la quimica escriba, ej. "Prueba de Embarazo"

    @Column(nullable = false, unique = true, length = 100)
    private String slug; // normalizado automaticamente en el servicio

    @Column(name = "creado_por")
    private UUID creadoPor;

    @Column(nullable = false)
    private Boolean activo = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    public TipoEstudio(String nombre, String slug, UUID creadoPor) {
        this.nombre = nombre;
        this.slug = slug;
        this.creadoPor = creadoPor;
        this.activo = true;
    }
}