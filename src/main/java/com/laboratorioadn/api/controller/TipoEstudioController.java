package com.laboratorioadn.api.controller;

import com.laboratorioadn.api.dto.TipoEstudioResponse;
import com.laboratorioadn.api.service.TipoEstudioService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/tipos-estudio")
@RequiredArgsConstructor
public class TipoEstudioController {

    private final TipoEstudioService tipoEstudioService;

    // Usado por el frontend para autocompletar mientras la quimica escribe
    // el nombre del estudio (para sugerirle tipos que ya existen).
    @GetMapping
    public ResponseEntity<List<TipoEstudioResponse>> buscar(
            @RequestParam(required = false) String search) {
        return ResponseEntity.ok(tipoEstudioService.buscar(search));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TipoEstudioResponse> renombrar(
            @PathVariable UUID id,
            @RequestBody Map<String, String> body) {
        String nuevoNombre = body.get("nombre");
        return ResponseEntity.ok(tipoEstudioService.renombrar(id, nuevoNombre));
    }
}