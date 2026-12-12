package edu.oakland.csi3370.equipment.dto;

import jakarta.validation.constraints.NotNull;

public record ReservationRequest(@NotNull
        Long userId, @NotNull
        Long equipmentId) {

}
