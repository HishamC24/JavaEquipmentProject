package edu.oakland.csi3370.model;

import java.util.Objects;

public class EquipmentAvailability {
  private final String equipmentId;
  private final EquipmentStatus status;
  private final boolean availableForReservation;
  private final boolean availableForCheckout;

  public EquipmentAvailability(
    String equipmentId,
    EquipmentStatus status,
    boolean availableForReservation,
    boolean availableForCheckout) {
      this.equipmentId = Objects.requireNonNull(equipmentId);
      this.status = Objects.requireNonNull(status);
      this.availableForReservation = availableForReservation;
      this.availableForCheckout = availableForCheckout;
  }

  public String getEquipmentId() {
    return equipmentId;
  }

  public EquipmentStatus getStatus() {
    return status;
  }

  public boolean isAvailableForReservation() {
    return availableForReservation;
  }

  public boolean isAvailableForCheckout() {
    return availableForCheckout;
  }
}
