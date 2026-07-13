package com.laboratorioadn.api.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Service
public class StorageService {

    @Value("${app.storage.base-path}")
    private String basePath;

    // Guarda el archivo fisicamente y regresa la ruta relativa
    // que se debe guardar en la columna storage_path de la BD.
    public String guardar(String rutaRelativa, MultipartFile archivo) {
        try {
            Path destino = Paths.get(basePath).resolve(rutaRelativa).normalize();
            Files.createDirectories(destino.getParent());
            archivo.transferTo(destino);
            return rutaRelativa;
        } catch (IOException e) {
            throw new RuntimeException("No se pudo guardar el archivo: " + e.getMessage(), e);
        }
    }

    public Resource obtener(String rutaRelativa) {
        Path ruta = Paths.get(basePath).resolve(rutaRelativa).normalize();
        if (!Files.exists(ruta)) {
            throw new RuntimeException("El archivo no existe en disco: " + rutaRelativa);
        }
        return new FileSystemResource(ruta);
    }

    public void eliminar(String rutaRelativa) {
        try {
            Path ruta = Paths.get(basePath).resolve(rutaRelativa).normalize();
            Files.deleteIfExists(ruta);
        } catch (IOException e) {
            throw new RuntimeException("No se pudo eliminar el archivo: " + e.getMessage(), e);
        }
    }
}