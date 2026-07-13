package com.laboratorioadn.api.service;

import com.laboratorioadn.api.dto.ActividadResponse;
import com.laboratorioadn.api.dto.DashboardResumenResponse;
import com.laboratorioadn.api.repository.ActividadLogRepository;
import com.laboratorioadn.api.repository.DocumentoRepository;
import com.laboratorioadn.api.repository.EstudioRepository;
import com.laboratorioadn.api.repository.PacienteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final PacienteRepository pacienteRepository;
    private final EstudioRepository estudioRepository;
    private final DocumentoRepository documentoRepository;
    private final ActividadLogRepository actividadLogRepository;

    @Transactional(readOnly = true)
    public DashboardResumenResponse obtenerResumen() {
        return new DashboardResumenResponse(
                pacienteRepository.contarActivos(),
                estudioRepository.count(),
                documentoRepository.count()
        );
    }

    @Transactional(readOnly = true)
    public List<ActividadResponse> obtenerActividadReciente(int limite) {
        return actividadLogRepository.findAllByOrderByCreatedAtDesc(PageRequest.of(0, limite)).stream()
                .map(a -> new ActividadResponse(a.getId(), a.getAccion(), a.getDescripcion(), a.getCreatedAt()))
                .toList();
    }
}