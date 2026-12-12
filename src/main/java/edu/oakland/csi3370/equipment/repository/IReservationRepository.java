package edu.oakland.csi3370.equipment.repository;

import java.util.List;
import java.util.Optional;

import edu.oakland.csi3370.equipment.domain.Reservation;

public interface IReservationRepository {

    Optional<Reservation> findById(Long reservationId);

    Optional<Reservation> findActiveByEquipmentId(Long equipmentId);

    List<Reservation> findActiveByUserId(Long userId);

    Reservation save(Reservation reservation);
}
