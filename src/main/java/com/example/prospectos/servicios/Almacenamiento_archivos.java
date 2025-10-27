package com.example.prospectos.servicios;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class Almacenamiento_archivos {

    // Inyectamos la ruta desde application.properties
    @Value("${file.upload-dir}")
    private String uploadDir;

    private Path uploadPath;

    /**
     * Inicializa: Crea el directorio de subida si no existe.
     */
    @PostConstruct
    public void init() {
        this.uploadPath = Paths.get(uploadDir);
        try {
            Files.createDirectories(uploadPath);
        } catch (IOException e) {
            throw new RuntimeException("No se pudo crear el directorio de subida", e);
        }
    }

    /**
     * Almacena un archivo MultipartFile en el disco y devuelve el nombre único.
     */
    public String storeFile(MultipartFile file) {
        try {
            if (file.isEmpty()) {
                throw new RuntimeException("Error: Archivo vacío");
            }

            // Generamos un nombre de archivo único para evitar colisiones
            String originalFileName = file.getOriginalFilename();
            String extension = originalFileName.substring(originalFileName.lastIndexOf("."));
            String uniqueFileName = UUID.randomUUID().toString() + extension;

            // Ruta de destino
            Path destinationFile = this.uploadPath.resolve(Paths.get(uniqueFileName))
                    .normalize().toAbsolutePath();

            // Copiamos el archivo al destino
            try (InputStream inputStream = file.getInputStream()) {
                Files.copy(inputStream, destinationFile, StandardCopyOption.REPLACE_EXISTING);
            }

            return uniqueFileName; // Devolvemos el nombre único
        } catch (IOException e) {
            throw new RuntimeException("No se pudo guardar el archivo " + file.getOriginalFilename(), e);
        }
    }

    /**
     * Carga un archivo como Recurso (para su descarga o visualización).
     */
    public Resource loadFileAsResource(String fileName) {
        try {
            Path filePath = this.uploadPath.resolve(fileName).normalize();
            Resource resource = new UrlResource(filePath.toUri());

            if (resource.exists()) {
                return resource;
            } else {
                throw new RuntimeException("Archivo no encontrado: " + fileName);
            }
        } catch (MalformedURLException ex) {
            throw new RuntimeException("Archivo no encontrado: " + fileName, ex);
        }
    }
}