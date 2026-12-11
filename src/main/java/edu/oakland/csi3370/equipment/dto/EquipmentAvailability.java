package edu.oakland.csi3370.equipment.dto;

import edu.oakland.csi3370.equipment.domain.EquipmentStatus;

/**
 * FR-7: returned by GET /api/equipment/{id}/availability.
 */
public record EquipmentAvailability(
        Long equipmentId,
        String name,
        String type,
        EquipmentStatus status,
        boolean availableForReservation,
        boolean availableForCheckout,
        String message) { }
