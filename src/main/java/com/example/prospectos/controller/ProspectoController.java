package com.example.prospectos.controller;

import com.example.prospectos.dto.EvaluacionDto;
import com.example.prospectos.model.Prospecto;
import com.example.prospectos.servicios.ProspectoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

@RestController
@RequestMapping("/api/prospectos") // URL base para todos los endpoints
@CrossOrigin // Permite peticiones desde un frontend (ej. localhost:3000)
public class ProspectoController {

    @Autowired
    private ProspectoService prospectoService;

    /**
     * Endpoint para PANTALLA DE CAPTURA DE PROSPECTO (Opción Enviar) [cite: 11]
     * Se consume como 'multipart/form-data'
     */
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Prospecto> crearProspecto(
            // Datos del prospecto
            @RequestParam("nombre") String nombre, // [cite: 6]
            @RequestParam("primerApellido") String primerApellido, // [cite: 7]
            @RequestParam(value = "segundoApellido", required = false) String segundoApellido, // [cite: 8]
            @RequestParam("telefono") String telefono, // [cite: 9]

            // Listas para los documentos [cite: 10]
            @RequestParam("nombresDocumentos") List<String> nombresDocumentos,
            @RequestParam("archivos") List<MultipartFile> archivos
    ) {
        try {
            Prospecto prospecto = new Prospecto();
            prospecto.setNombre(nombre);
            prospecto.setPrimerApellido(primerApellido);
            prospecto.setSegundoApellido(segundoApellido);
            prospecto.setTelefono(telefono);

            Prospecto prospectoGuardado = prospectoService.crearProspecto(prospecto, nombresDocumentos, archivos);
            return new ResponseEntity<>(prospectoGuardado, HttpStatus.CREATED);
        } catch (Exception e) {
            // Manejo básico de errores
            return new ResponseEntity<>(null, HttpStatus.BAD_REQUEST);
        }
    }

    /**
     * Endpoint para PANTALLA LISTADO DE PROSPECTOS [cite: 15]
     */
    @GetMapping
    public ResponseEntity<List<Prospecto>> obtenerTodosLosProspectos() {
        List<Prospecto> prospectos = prospectoService.obtenerTodosLosProspectos();
        // Nota: Idealmente, aquí devolverías un DTO más ligero (solo nombre, apellidos, estatus)
        // Pero para simplificar, devolvemos la entidad completa.
        return ResponseEntity.ok(prospectos);
    }

    /**
     * Endpoint para ver el detalle en PANTALLA LISTADO [cite: 17]
     * y para cargar los datos en PANTALLA EVALUACIÓN [cite: 19]
     */
    @GetMapping("/{id}")
    public ResponseEntity<Prospecto> obtenerProspectoPorId(@PathVariable Long id) {
        try {
            Prospecto prospecto = prospectoService.obtenerProspectoPorId(id);
            return ResponseEntity.ok(prospecto);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    /**
     * Endpoint para PANTALLA EVALUACIÓN (Botones Autorizar/Rechazar) [cite: 19]
     */
    @PutMapping("/{id}/evaluar")
    public ResponseEntity<Prospecto> evaluarProspecto(@PathVariable Long id, @RequestBody EvaluacionDto evaluacionDto) {
        try {
            Prospecto prospectoActualizado = prospectoService.evaluarProspecto(
                    id,
                    evaluacionDto.getEstatus(),
                    evaluacionDto.getObservaciones()
            );
            return ResponseEntity.ok(prospectoActualizado);
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
        } catch (RuntimeException e) {
            // Prospecto no encontrado
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }
}