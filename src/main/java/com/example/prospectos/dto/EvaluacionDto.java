package com.example.prospectos.dto;

import com.example.prospectos.model.EstatusProspecto;
import lombok.Data;

// DTO para recibir la evaluación
@Data
public class EvaluacionDto {
    private EstatusProspecto estatus; // Será AUTORIZADO o RECHAZADO
    private String observaciones; // Obligatorio si estatus es RECHAZADO [cite: 19]
}
