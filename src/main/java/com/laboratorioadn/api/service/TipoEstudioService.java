package com.laboratorioadn.api.service;

import com.laboratorioadn.api.dto.TipoEstudioResponse;
import com.laboratorioadn.api.model.TipoEstudio;
import com.laboratorioadn.api.repository.TipoEstudioRepository;
import com.laboratorioadn.api.util.SlugUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TipoEstudioService {

    private final TipoEstudioRepository tipoEstudioRepository;

    // El corazon del requisito: la quimica escribe el nombre libremente.
    // Si ya existe (por su slug), se reutiliza. Si no, se crea al vuelo.
    // Asi nunca se le imponen carpetas fijas ni se duplican por mayusculas/acentos.
    @Transactional
    public TipoEstudio buscarOCrear(String nombre, UUID usuarioId) {
        String slug = SlugUtil.generar(nombre);

        return tipoEstudioRepository.findBySlug(slug)
                .orElseGet(() -> {
                    TipoEstudio nuevo = new TipoEstudio();
                    nuevo.setNombre(nombre.trim());
                    nuevo.setSlug(slug);
                    nuevo.setCreadoPor(usuarioId);
                    nuevo.setActivo(true);
                    nuevo.setCreatedAt(OffsetDateTime.now());
                    return tipoEstudioRepository.save(nuevo);
                });
    }

    @Transactional
    public TipoEstudioResponse renombrar(UUID id, String nuevoNombre) {
        TipoEstudio tipo = tipoEstudioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Tipo de estudio no encontrado: " + id));

        String nuevoSlug = SlugUtil.generar(nuevoNombre);

        tipoEstudioRepository.findBySlug(nuevoSlug).ifPresent(existente -> {
            if (!existente.getId().equals(id)) {
                throw new IllegalArgumentException("Ya existe un tipo de estudio llamado '" + existente.getNombre() + "'");
            }
        });

        tipo.setNombre(nuevoNombre.trim());
        tipo.setSlug(nuevoSlug);
        TipoEstudio actualizado = tipoEstudioRepository.save(tipo);

        return new TipoEstudioResponse(actualizado.getId(), actualizado.getNombre(), actualizado.getSlug());
    }

    @Transactional(readOnly = true)
    public List<TipoEstudioResponse> buscar(String search) {
        String termino = (search == null) ? "" : search;
        return tipoEstudioRepository.buscar(termino).stream()
                .map(t -> new TipoEstudioResponse(t.getId(), t.getNombre(), t.getSlug()))
                .toList();
    }
}