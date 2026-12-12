package edu.oakland.csi3370.equipment.dto;

import edu.oakland.csi3370.equipment.domain.Reservation;
import edu.oakland.csi3370.equipment.domain.ReservationStatus;
import java.time.LocalDate;

public record ReservationResponse(
        Long reservationId,
        Long userId,
        Long equipmentId,
        String equipmentName,
        LocalDate reservationDate,
        ReservationStatus status) {

    public static ReservationResponse from(Reservation r) {
        return new ReservationResponse(
                r.getReservationId(),
                r.getUser().getUserId(),
                r.getEquipment().getEquipmentId(),
                r.getEquipment().getName(),
                r.getReservationDate(),
                r.getStatus());
    }
}
