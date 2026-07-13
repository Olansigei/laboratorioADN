package com.laboratorioadn.api.service;

import com.laboratorioadn.api.dto.EstudioRequest;
import com.laboratorioadn.api.dto.EstudioResponse;
import com.laboratorioadn.api.exception.RecursoNoEncontradoException;
import com.laboratorioadn.api.model.Estudio;
import com.laboratorioadn.api.model.Paciente;
import com.laboratorioadn.api.model.TipoEstudio;
import com.laboratorioadn.api.repository.DocumentoRepository;
import com.laboratorioadn.api.repository.EstudioRepository;
import com.laboratorioadn.api.repository.PacienteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EstudioService {

    private final EstudioRepository estudioRepository;
    private final PacienteRepository pacienteRepository;
    private final DocumentoRepository documentoRepository;
    private final TipoEstudioService tipoEstudioService;
    private final ActividadLogService actividadLogService;
    private final StorageService storageService;

    @Transactional(readOnly = true)
    public List<EstudioResponse> listarPorPaciente(UUID pacienteId) {
        if (!pacienteRepository.existsById(pacienteId)) {
            throw new RecursoNoEncontradoException("Paciente no encontrado: " + pacienteId);
        }
        return estudioRepository.findByPacienteIdOrderByFechaEstudioDesc(pacienteId).stream()
                .map(this::convertirAResponse)
                .toList();
    }

    @Transactional
    public EstudioResponse crear(UUID pacienteId, EstudioRequest request, UUID usuarioId) {
        Paciente paciente = pacienteRepository.findById(pacienteId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Paciente no encontrado: " + pacienteId));

        // Aqui esta el flujo clave: la subcarpeta (tipo de estudio) se
        // busca o se crea segun el nombre libre que escriba la quimica.
        TipoEstudio tipoEstudio = tipoEstudioService.buscarOCrear(request.getTipoEstudioNombre(), usuarioId);

        Estudio estudio = new Estudio();
        estudio.setPaciente(paciente);
        estudio.setTipoEstudio(tipoEstudio);
        estudio.setFechaEstudio(request.getFechaEstudio());
        estudio.setEstado("PENDIENTE");
        estudio.setCreadoPor(usuarioId);
        estudio.setCreatedAt(OffsetDateTime.now());
        estudio.setUpdatedAt(OffsetDateTime.now());

        Estudio guardado = estudioRepository.save(estudio);

        actividadLogService.registrar(
                usuarioId,
                paciente.getId(),
                guardado.getId(),
                null,
                "CARPETA_CREADA",
                "Estudio " + tipoEstudio.getNombre() + " registrado para " + paciente.getNombreCompleto()
        );

        return convertirAResponse(guardado);
    }

    @Transactional
    public void eliminar(UUID estudioId) {
        Estudio estudio = estudioRepository.findById(estudioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Estudio no encontrado: " + estudioId));

        // Borra primero los archivos fisicos del disco, antes de borrar los
        // registros (la BD hace cascade solo en las filas, no en el disco).
        documentoRepository.findByEstudioIdOrderByCreatedAtDesc(estudioId)
                .forEach(doc -> storageService.eliminar(doc.getStoragePath()));

        estudioRepository.delete(estudio);

        actividadLogService.registrar(
                null,
                estudio.getPaciente().getId(),
                null,
                null,
                "CARPETA_ELIMINADA",
                "Se elimino el estudio " + estudio.getTipoEstudio().getNombre() + " del " + estudio.getFechaEstudio()
        );
    }

    private EstudioResponse convertirAResponse(Estudio e) {
        long totalDocumentos = documentoRepository.countByEstudioId(e.getId());
        return new EstudioResponse(
                e.getId(),
                e.getPaciente().getId(),
                e.getTipoEstudio().getId(),
                e.getTipoEstudio().getNombre(),
                e.getFechaEstudio(),
                e.getEstado(),
                totalDocumentos
        );
    }
}