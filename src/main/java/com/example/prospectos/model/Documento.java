package com.example.prospectos.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
public class Documento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nombreDocumento; //

    @Column(nullable = false)
    private String rutaArchivo; // Guardamos la ruta donde se almacena el archivo

    // Relación: Muchos documentos pertenecen a un prospecto
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "prospecto_id", nullable = false)
    private Prospecto prospecto;

    // Omitimos el campo 'prospecto' del toString para evitar recursión infinita
    @Override
    public String toString() {
        return "Documento{" +
                "id=" + id +
                ", nombreDocumento='" + nombreDocumento + '\'' +
                ", rutaArchivo='" + rutaArchivo + '\'' +
                '}';
    }
}
