package com.laboratorioadn.api.service;

import com.laboratorioadn.api.dto.DocumentoDetalleResponse;
import com.laboratorioadn.api.dto.DocumentoResponse;
import com.laboratorioadn.api.exception.RecursoNoEncontradoException;
import com.laboratorioadn.api.model.Documento;
import com.laboratorioadn.api.model.Estudio;
import com.laboratorioadn.api.repository.DocumentoRepository;
import com.laboratorioadn.api.repository.EstudioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DocumentoService {

    private static final String BUCKET_LOGICO = "pdf"; // solo para nombrar, no es un bucket real

    private final DocumentoRepository documentoRepository;
    private final EstudioRepository estudioRepository;
    private final StorageService storageService;
    private final ActividadLogService actividadLogService;

    @Transactional(readOnly = true)
    public DocumentoDetalleResponse obtenerDetalle(UUID documentoId) {
        Documento documento = buscarOFallar(documentoId);
        Estudio estudio = documento.getEstudio();
        return new DocumentoDetalleResponse(
                documento.getId(),
                documento.getNombreArchivo(),
                documento.getTamanoBytes(),
                documento.getCreatedAt(),
                estudio.getId(),
                estudio.getTipoEstudio().getNombre(),
                estudio.getFechaEstudio(),
                estudio.getPaciente().getId(),
                estudio.getPaciente().getNombreCompleto(),
                estudio.getPaciente().getCodigo()
        );
    }

    @Transactional(readOnly = true)
    public List<DocumentoResponse> listarPorEstudio(UUID estudioId) {
        if (!estudioRepository.existsById(estudioId)) {
            throw new RecursoNoEncontradoException("Estudio no encontrado: " + estudioId);
        }
        return documentoRepository.findByEstudioIdOrderByCreatedAtDesc(estudioId).stream()
                .map(this::convertirAResponse)
                .toList();
    }

    @Transactional
    public DocumentoResponse subir(UUID estudioId, MultipartFile archivo, UUID usuarioId) {
        if (archivo.isEmpty()) {
            throw new IllegalArgumentException("El archivo esta vacio");
        }
        if (!"application/pdf".equals(archivo.getContentType())) {
            throw new IllegalArgumentException("Solo se permiten archivos PDF");
        }
        if (!esPdfValido(archivo)) {
            throw new IllegalArgumentException("El archivo no es un PDF valido (el contenido no coincide con su extension)");
        }

        Estudio estudio = estudioRepository.findById(estudioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Estudio no encontrado: " + estudioId));

        // Construye una ruta legible en disco: pacientes/P-0001/quimica-sanguinea/2026-07-04-1530-archivo.pdf
        String nombreOriginal = limpiarNombreArchivo(archivo.getOriginalFilename());
        String marcaTiempo = String.valueOf(System.currentTimeMillis());
        String rutaRelativa = "pacientes/%s/%s/%s-%s".formatted(
                estudio.getPaciente().getCodigo(),
                estudio.getTipoEstudio().getSlug(),
                marcaTiempo,
                nombreOriginal
        );

        storageService.guardar(rutaRelativa, archivo);

        Documento documento = new Documento();
        documento.setEstudio(estudio);
        documento.setNombreArchivo(nombreOriginal);
        documento.setStoragePath(rutaRelativa);
        documento.setMimeType("application/pdf");
        documento.setTamanoBytes(archivo.getSize());
        documento.setSubidoPor(usuarioId);
        documento.setCreatedAt(OffsetDateTime.now());

        Documento guardado = documentoRepository.save(documento);

        actividadLogService.registrar(
                usuarioId,
                estudio.getPaciente().getId(),
                estudio.getId(),
                guardado.getId(),
                "PDF_SUBIDO",
                "Se subio " + nombreOriginal + " en " + estudio.getTipoEstudio().getNombre()
        );

        return convertirAResponse(guardado);
    }

    @Transactional
    public Resource descargar(UUID documentoId) {
        Documento documento = buscarOFallar(documentoId);

        actividadLogService.registrar(
                null,
                documento.getEstudio().getPaciente().getId(),
                documento.getEstudio().getId(),
                documento.getId(),
                "PDF_DESCARGADO",
                "Se descargo " + documento.getNombreArchivo()
        );

        return storageService.obtener(documento.getStoragePath());
    }

    @Transactional
    public void eliminar(UUID documentoId) {
        Documento documento = buscarOFallar(documentoId);
        storageService.eliminar(documento.getStoragePath());
        documentoRepository.delete(documento);
    }

    private Documento buscarOFallar(UUID documentoId) {
        return documentoRepository.findById(documentoId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Documento no encontrado: " + documentoId));
    }

    // Los primeros 5 bytes de un PDF real siempre son "%PDF-".
    // Esto evita que alguien renombre un .exe u otro archivo a .pdf
    // y falsifique el Content-Type (que el navegador manda, pero
    // es facil de manipular desde herramientas como Postman/curl).
    private boolean esPdfValido(MultipartFile archivo) {
        try {
            byte[] cabecera = new byte[5];
            int leidos = archivo.getInputStream().read(cabecera);
            return leidos == 5 && "%PDF-".equals(new String(cabecera, java.nio.charset.StandardCharsets.US_ASCII));
        } catch (java.io.IOException e) {
            return false;
        }
    }

    private String limpiarNombreArchivo(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            return "documento.pdf";
        }
        return nombre.replaceAll("[^a-zA-Z0-9.\\-_]", "_");
    }

    private DocumentoResponse convertirAResponse(Documento d) {
        return new DocumentoResponse(
                d.getId(),
                d.getEstudio().getId(),
                d.getNombreArchivo(),
                d.getTamanoBytes(),
                d.getCreatedAt()
        );
    }
}