package edu.oakland.csi3370.service;

import edu.oakland.csi3370.model.Equipment;
import edu.oakland.csi3370.model.EquipmentAvailability;
import edu.oakland.csi3370.model.EquipmentStatus;
import edu.oakland.csi3370.repository.IEquipmentRepository;
import java.util.NoSuchElementException;
import java.util.Objects;

public class EquipmentAvailabilityService {
  private final IEquipmentRepository equipmentRepository;

  public EquipmentAvailabilityService(IEquipmentRepository equipmentRepository) {
    this.equipmentRepository = Objects.requireNonNull(equipmentRepository);
  }

  public EquipmentAvailability getAvailability(String equipmentId) {
    Equipment equipment = equipmentRepository.findById(equipmentId)
        .orElseThrow(() -> new NoSuchElementException("Equipment not found: " + equipmentId));
    return evaluate(equipment);
  }

  public boolean isAvailableForReservation(String equipmentId) {
    return getAvailability(equipmentId).isAvailableForReservation();
  }

  public boolean isAvailableForCheckout(String equipmentId) {
    return getAvailability(equipmentId).isAvailableForCheckout();
  }

  /**
   * Applies the availability rules to an equipment record
   * <p>Reservation: the equipment must be AVAILABLE and flagged available
   * Checkout: the equipment must be AVAILABLE, or RESERVED
   */
  public EquipmentAvailability evaluate(Equipment equipment) {
    Objects.requireNonNull(equipment);
    EquipmentStatus status = equipment.getStatus();
    boolean reservable = status == EquipmentStatus.AVAILABLE && equipment.isAvailable();
    boolean checkoutable = reservable || status == EquipmentStatus.RESERVED;
    return new EquipmentAvailability(equipment.getId(), status, reservable, checkoutable);
  }
}
