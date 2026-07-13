package com.laboratorioadn.api.service;

import com.laboratorioadn.api.dto.PacienteRequest;
import com.laboratorioadn.api.dto.PacienteResponse;
import com.laboratorioadn.api.exception.RecursoNoEncontradoException;
import com.laboratorioadn.api.model.Paciente;
import com.laboratorioadn.api.repository.EstudioRepository;
import com.laboratorioadn.api.repository.PacienteRepository;
import com.laboratorioadn.api.repository.PacienteSpecifications;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class PacienteService {

    private final PacienteRepository pacienteRepository;
    private final EstudioRepository estudioRepository;
    private final ActividadLogService actividadLogService;

    @Transactional(readOnly = true)
    public Page<PacienteResponse> listar(String search, String sexo, LocalDate fechaDesde, LocalDate fechaHasta, Pageable pageable) {
        Specification<Paciente> filtro = Stream.of(
                        PacienteSpecifications.activos(),
                        PacienteSpecifications.buscarPorTexto(search),
                        PacienteSpecifications.conSexo(sexo),
                        PacienteSpecifications.registradoDesde(fechaDesde),
                        PacienteSpecifications.registradoHasta(fechaHasta)
                )
                .filter(Objects::nonNull)
                .reduce(Specification.unrestricted(), Specification::and);
        return pacienteRepository.findAll(filtro, pageable)
                .map(this::convertirAResponse);
    }

    @Transactional(readOnly = true)
    public PacienteResponse obtenerPorId(UUID id) {
        Paciente paciente = buscarEntidadOFallar(id);
        return convertirAResponse(paciente);
    }

    @Transactional
    public PacienteResponse crear(PacienteRequest request) {
        Paciente paciente = new Paciente();
        paciente.setCodigo(generarSiguienteCodigo());
        paciente.setNombreCompleto(request.getNombreCompleto());
        paciente.setFechaNacimiento(request.getFechaNacimiento());
        paciente.setSexo(request.getSexo());
        paciente.setTelefono(request.getTelefono());
        paciente.setEmail(request.getEmail());
        paciente.setNotas(request.getNotas());
        paciente.setFechaRegistro(LocalDate.now());
        paciente.setActivo(true);
        paciente.setCreatedAt(OffsetDateTime.now());
        paciente.setUpdatedAt(OffsetDateTime.now());

        Paciente guardado = pacienteRepository.save(paciente);
        return convertirAResponse(guardado);
    }

    @Transactional
    public PacienteResponse actualizar(UUID id, PacienteRequest request) {
        Paciente paciente = buscarEntidadOFallar(id);

        paciente.setNombreCompleto(request.getNombreCompleto());
        paciente.setFechaNacimiento(request.getFechaNacimiento());
        paciente.setSexo(request.getSexo());
        paciente.setTelefono(request.getTelefono());
        paciente.setEmail(request.getEmail());
        paciente.setNotas(request.getNotas());
        paciente.setUpdatedAt(OffsetDateTime.now());

        Paciente actualizado = pacienteRepository.save(paciente);

        actividadLogService.registrar(
                null,
                actualizado.getId(),
                null,
                null,
                "PACIENTE_ACTUALIZADO",
                "Se actualizaron los datos de " + actualizado.getNombreCompleto()
        );

        return convertirAResponse(actualizado);
    }

    @Transactional
    public void eliminar(UUID id) {
        Paciente paciente = buscarEntidadOFallar(id);
        paciente.setActivo(false); // soft delete, no se borra fisicamente
        pacienteRepository.save(paciente);
    }

    private Paciente buscarEntidadOFallar(UUID id) {
        return pacienteRepository.findById(id)
                .filter(Paciente::getActivo)
                .orElseThrow(() -> new RecursoNoEncontradoException("Paciente no encontrado: " + id));
    }

    private String generarSiguienteCodigo() {
        return pacienteRepository.obtenerUltimoCodigo()
                .map(ultimo -> {
                    int numero = Integer.parseInt(ultimo.replace("P-", "")) + 1;
                    return String.format("P-%04d", numero);
                })
                .orElse("P-0001");
    }

    private PacienteResponse convertirAResponse(Paciente p) {
        long totalEstudios = estudioRepository.countByPacienteId(p.getId());
        return new PacienteResponse(
                p.getId(),
                p.getCodigo(),
                p.getNombreCompleto(),
                p.getFechaNacimiento(),
                p.getSexo(),
                p.getTelefono(),
                p.getEmail(),
                p.getNotas(),
                p.getFechaRegistro(),
                totalEstudios
        );
    }
}