package com.laboratorioadn.api.controller;

import com.laboratorioadn.api.dto.EstudioRequest;
import com.laboratorioadn.api.dto.EstudioResponse;
import com.laboratorioadn.api.service.EstudioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/pacientes/{pacienteId}/estudios")
@RequiredArgsConstructor
public class EstudioController {

    private final EstudioService estudioService;

    @GetMapping
    public ResponseEntity<List<EstudioResponse>> listar(@PathVariable UUID pacienteId) {
        return ResponseEntity.ok(estudioService.listarPorPaciente(pacienteId));
    }

    @PostMapping
    public ResponseEntity<EstudioResponse> crear(
            @PathVariable UUID pacienteId,
            @Valid @RequestBody EstudioRequest request) {
        // TODO: cuando se agregue JWT, tomar el usuarioId del token en vez de null
        UUID usuarioId = null;
        EstudioResponse creado = estudioService.crear(pacienteId, request, usuarioId);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    @DeleteMapping("/{estudioId}")
    public ResponseEntity<Void> eliminar(
            @PathVariable UUID pacienteId,
            @PathVariable UUID estudioId) {
        estudioService.eliminar(estudioId);
        return ResponseEntity.noContent().build();
    }
}