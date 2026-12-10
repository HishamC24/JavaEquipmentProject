package edu.oakland.csi3370.repository;

import edu.oakland.csi3370.model.Reservation;
import java.util.List;
import java.util.Optional;

public interface IReservationRepository {
  Optional<Reservation> findById(String reservationId);
  List<Reservation> findByUserId(String userId);
  Reservation save(Reservation reservation);
} 
