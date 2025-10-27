package com.example.prospectos.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.ArrayList;
import java.util.List;

@Entity
@Data // Genera getters, setters, toString, etc.
@NoArgsConstructor
public class Prospecto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nombre; // [cite: 6]

    @Column(nullable = false)
    private String primerApellido; // [cite: 7]

    private String segundoApellido; // [cite: 8]

    @Column(nullable = false)
    private String telefono; // [cite: 9]

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstatusProspecto estatus; //

    private String observacionesRechazo; // [cite: 17, 19]

    // Relación: Un prospecto tiene muchos documentos
    // cascade = CascadeType.ALL: Si borro un prospecto, se borran sus documentos.
    // orphanRemoval = true: Si quito un documento de esta lista, se borra de la DB.
    @OneToMany(mappedBy = "prospecto", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Documento> documentos = new ArrayList<>(); //

    // Método útil para sincronizar la relación bidireccional
    public void addDocumento(Documento documento) {
        documentos.add(documento);
        documento.setProspecto(this);
    }
}