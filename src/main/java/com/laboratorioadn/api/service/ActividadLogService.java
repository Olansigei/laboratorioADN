package com.laboratorioadn.api.service;

import com.laboratorioadn.api.model.ActividadLog;
import com.laboratorioadn.api.repository.ActividadLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ActividadLogService {

    private final ActividadLogRepository actividadLogRepository;

    @Transactional
    public void registrar(UUID usuarioId, UUID pacienteId, UUID estudioId, UUID documentoId,
                          String accion, String descripcion) {
        ActividadLog log = new ActividadLog();
        log.setUsuarioId(usuarioId);
        log.setPacienteId(pacienteId);
        log.setEstudioId(estudioId);
        log.setDocumentoId(documentoId);
        log.setAccion(accion);
        log.setDescripcion(descripcion);
        log.setCreatedAt(OffsetDateTime.now());
        actividadLogRepository.save(log);
    }
}