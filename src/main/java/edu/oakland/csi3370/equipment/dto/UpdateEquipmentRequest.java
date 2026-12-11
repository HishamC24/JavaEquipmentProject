package edu.oakland.csi3370.equipment.dto;

import edu.oakland.csi3370.equipment.domain.EquipmentStatus;

/**
 * Body for PUT /api/equipment/{id}. Any field left out (null) is not changed.
 */
public record UpdateEquipmentRequest(
        String name,
        String type,
        EquipmentStatus status) { }
