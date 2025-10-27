package com.example.prospectos.repository;

import com.example.prospectos.model.Documento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DocumentoRepository extends JpaRepository<Documento, Long> {
    // Métodos CRUD básicos para documentos
}