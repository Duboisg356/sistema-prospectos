package com.example.prospectos.repository;

import com.example.prospectos.model.Prospecto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProspectoRepository extends JpaRepository<Prospecto, Long> {
    // Spring Data JPA crea la implementación automáticamente
    // Podemos añadir métodos de búsqueda personalizados si es necesario
}