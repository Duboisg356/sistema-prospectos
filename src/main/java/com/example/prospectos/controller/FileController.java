package com.example.prospectos.controller;

import com.example.prospectos.servicios.Almacenamiento_archivos;
import com.example.prospectos.servicios.Almacenamiento_archivos;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.io.IOException;

@RestController
@RequestMapping("/api/documentos") // URL base para los archivos
@CrossOrigin
public class FileController {

    @Autowired
    private Almacenamiento_archivos fileStorageService;

    /**
     * Endpoint para descargar/visualizar un documento
     * El 'fileName' es el nombre único que guardamos en la base de datos
     * (ej. "a1b2c3d4-e5f6-7890-g1h2-i3j4k5l6m7n8.pdf")
     */
    @GetMapping("/{fileName:.+}")
    public ResponseEntity<Resource> downloadFile(@PathVariable String fileName, HttpServletRequest request) {
        // 1. Cargar el archivo como un recurso
        Resource resource = fileStorageService.loadFileAsResource(fileName);

        // 2. Determinar el tipo de contenido del archivo (MIME type)
        String contentType = null;
        try {
            contentType = request.getServletContext().getMimeType(resource.getFile().getAbsolutePath());
        } catch (IOException ex) {
            // Manejar error o establecer un tipo por defecto
        }

        // Tipo por defecto si no se puede determinar
        if(contentType == null) {
            contentType = "application/octet-stream";
        }

        // 3. Construir la respuesta
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                // Esta cabecera sugiere al navegador cómo manejar el archivo:
                // 'inline' intenta mostrarlo (ej. un PDF o imagen)
                // 'attachment' fuerza la descarga
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + resource.getFilename() + "\"")
                .body(resource);
    }
}