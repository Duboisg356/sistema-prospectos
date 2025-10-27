package com.example.prospectos.servicios;

import com.example.prospectos.model.Documento;
import com.example.prospectos.model.EstatusProspecto;
import com.example.prospectos.model.Prospecto;
import com.example.prospectos.repository.ProspectoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

@Service
public class ProspectoService {

    @Autowired
    private ProspectoRepository prospectoRepository;

    @Autowired
    private Almacenamiento_archivos fileStorageService;

    // PANTALLA DE CAPTURA [cite: 4]
    @Transactional // Asegura que todo se guarde, o nada si hay un error
    public Prospecto crearProspecto(Prospecto prospecto, List<String> nombresDocumentos, List<MultipartFile> archivos) {

        // 1. Validar que tengamos la misma cantidad de nombres que de archivos
        if (nombresDocumentos.size() != archivos.size() || archivos.isEmpty()) {
            throw new IllegalArgumentException("Debe proporcionar al menos un documento y cada documento debe tener un nombre y un archivo.");
        }

        // 2. Establecer el estatus inicial
        prospecto.setEstatus(EstatusProspecto.ENVIADO); //

        // 3. Guardar los archivos y crear las entidades Documento
        for (int i = 0; i < archivos.size(); i++) {
            MultipartFile archivo = archivos.get(i);
            String nombreDoc = nombresDocumentos.get(i);

            // Guardar el archivo en el disco
            String nombreArchivoGuardado = fileStorageService.storeFile(archivo);

            // Crear la entidad Documento
            Documento doc = new Documento();
            doc.setNombreDocumento(nombreDoc);
            doc.setRutaArchivo(nombreArchivoGuardado);

            // Añadir el documento al prospecto (esto sincroniza la relación)
            prospecto.addDocumento(doc);
        }

        // 4. Guardar el prospecto y sus documentos en la base de datos [cite: 11, 21]
        return prospectoRepository.save(prospecto);
    }

    // PANTALLA LISTADO DE PROSPECTOS [cite: 15]
    public List<Prospecto> obtenerTodosLosProspectos() {
        return prospectoRepository.findAll();
    }

    // PANTALLA LISTADO (al seleccionar) [cite: 17] y PANTALLA EVALUACIÓN [cite: 19]
    public Prospecto obtenerProspectoPorId(Long id) {
        return prospectoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Prospecto no encontrado con id: " + id));
    }

    // PANTALLA EVALUACIÓN [cite: 19]
    @Transactional
    public Prospecto evaluarProspecto(Long id, EstatusProspecto nuevoEstatus, String observaciones) {

        Prospecto prospecto = obtenerProspectoPorId(id);

        // Validar que solo se pueda evaluar si está 'ENVIADO'
        if (prospecto.getEstatus() != EstatusProspecto.ENVIADO) {
            throw new IllegalStateException("Este prospecto ya ha sido evaluado.");
        }

        // Validar observaciones si es RECHAZADO [cite: 19]
        if (nuevoEstatus == EstatusProspecto.RECHAZADO) {
            if (observaciones == null || observaciones.trim().isEmpty()) {
                throw new IllegalArgumentException("Las observaciones son obligatorias para un rechazo."); // [cite: 19]
            }
            prospecto.setObservacionesRechazo(observaciones); // [cite: 17]
            prospecto.setEstatus(EstatusProspecto.RECHAZADO); // [cite: 13]
        } else if (nuevoEstatus == EstatusProspecto.AUTORIZADO) {
            prospecto.setEstatus(EstatusProspecto.AUTORIZADO); //
            prospecto.setObservacionesRechazo(null); // Limpiar por si acaso
        } else {
            throw new IllegalArgumentException("La evaluación solo puede ser AUTORIZADO o RECHAZADO.");
        }

        return prospectoRepository.save(prospecto);
    }
}