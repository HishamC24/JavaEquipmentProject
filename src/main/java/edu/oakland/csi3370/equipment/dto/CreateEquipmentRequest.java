package edu.oakland.csi3370.equipment.dto;

import edu.oakland.csi3370.equipment.domain.EquipmentStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

//Body for POST /api/equipment. status is optional and defaults to AVAILABLE.
public record CreateEquipmentRequest(
        @NotNull
        Long equipmentId,
        @NotBlank
        String name,
        @NotBlank
        String type,
        EquipmentStatus status) {

}
