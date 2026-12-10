package edu.oakland.csi3370.service;

import edu.oakland.csi3370.model.Equipment;
import edu.oakland.csi3370.model.EquipmentStatus;
import edu.oakland.csi3370.model.Reservation;
import edu.oakland.csi3370.model.ReservationStatus;
import edu.oakland.csi3370.model.User;
import edu.oakland.csi3370.repository.IEquipmentRepository;
import edu.oakland.csi3370.repository.IReservationRepository;
import edu.oakland.csi3370.repository.IUserRepository;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.UUID;

public class ReservationService {
  private final IReservationRepository reservationRepository;
  private final IEquipmentRepository equipmentRepository;
  private final IUserRepository userRepository;
  private final Clock clock;

  public ReservationService(
      IReservationRepository reservationRepository,
      IEquipmentRepository equipmentRepository,
      IUserRepository userRepository) {
    this(reservationRepository, equipmentRepository, userRepository, Clock.systemDefaultZone());
  }

  public ReservationService(
      IReservationRepository reservationRepository,
      IEquipmentRepository equipmentRepository,
      IUserRepository userRepository,
      Clock clock) {
    this.reservationRepository = Objects.requireNonNull(reservationRepository);
    this.equipmentRepository = Objects.requireNonNull(equipmentRepository);
    this.userRepository = Objects.requireNonNull(userRepository);
    this.clock = Objects.requireNonNull(clock);
  }

  public Reservation createReservation(String userId, String equipmentId) {
    User user = userRepository.findById(userId)
        .orElseThrow(() -> new NoSuchElementException("User not found: " + userId));
    Equipment equipment = equipmentRepository.findById(equipmentId)
        .orElseThrow(() -> new NoSuchElementException("Equipment not found: " + equipmentId));

    Reservation reservation = new Reservation(
        UUID.randomUUID().toString(),
        user.getId(),
        equipment.getId(),
        LocalDateTime.now(clock),
        ReservationStatus.ACTIVE);
    Reservation saved = reservationRepository.save(reservation);

    equipmentRepository.save(new Equipment(
        equipment.getId(),
        equipment.getName(),
        equipment.getType(),
        EquipmentStatus.RESERVED,
        false));

    List<String> reservationIds = new ArrayList<>(user.getCurrentReservationIds());
    reservationIds.add(saved.getId());
    userRepository.save(new User(
        user.getId(),
        user.getRole(),
        reservationIds,
        user.getActiveCheckoutIds()));

    return saved;
  }

  public Reservation getReservation(String reservationId) {
    return reservationRepository.findById(reservationId)
        .orElseThrow(() -> new NoSuchElementException("Reservation not found: " + reservationId));
  }
}
