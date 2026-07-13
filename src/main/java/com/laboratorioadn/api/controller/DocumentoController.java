package com.laboratorioadn.api.controller;

import com.laboratorioadn.api.dto.DocumentoDetalleResponse;
import com.laboratorioadn.api.dto.DocumentoResponse;
import com.laboratorioadn.api.service.DocumentoService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class DocumentoController {

    private final DocumentoService documentoService;

    @GetMapping("/api/documentos/{id}")
    public ResponseEntity<DocumentoDetalleResponse> obtenerDetalle(@PathVariable UUID id) {
        return ResponseEntity.ok(documentoService.obtenerDetalle(id));
    }

    @GetMapping("/api/estudios/{estudioId}/documentos")
    public ResponseEntity<List<DocumentoResponse>> listar(@PathVariable UUID estudioId) {
        return ResponseEntity.ok(documentoService.listarPorEstudio(estudioId));
    }

    @PostMapping(value = "/api/estudios/{estudioId}/documentos", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<DocumentoResponse> subir(
            @PathVariable UUID estudioId,
            @RequestParam("archivo") MultipartFile archivo) {
        // TODO: cuando se agregue JWT, tomar el usuarioId del token en vez de null
        UUID usuarioId = null;
        DocumentoResponse creado = documentoService.subir(estudioId, archivo, usuarioId);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    @GetMapping("/api/documentos/{id}/descargar")
    public ResponseEntity<Resource> descargar(@PathVariable UUID id) {
        Resource archivo = documentoService.descargar(id);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + archivo.getFilename() + "\"")
                .body(archivo);
    }

    @DeleteMapping("/api/documentos/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable UUID id) {
        documentoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}