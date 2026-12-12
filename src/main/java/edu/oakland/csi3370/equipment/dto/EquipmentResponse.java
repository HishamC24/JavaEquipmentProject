package edu.oakland.csi3370.equipment.dto;

import edu.oakland.csi3370.equipment.domain.Equipment;
import edu.oakland.csi3370.equipment.domain.EquipmentStatus;

public record EquipmentResponse(
        Long equipmentId,
        String name,
        String type,
        EquipmentStatus status,
        boolean available) {

    public static EquipmentResponse from(Equipment e) {
        return new EquipmentResponse(
                e.getEquipmentId(),
                e.getName(),
                e.getType(),
                e.getStatus(),
                e.isAvailable());
    }
}
