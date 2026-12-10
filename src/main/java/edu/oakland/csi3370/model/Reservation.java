package edu.oakland.csi3370.model;

import java.time.LocalDateTime;
import java.util.Objects;

public class Reservation {
  private final String id;
  private final String userId;
  private final String equipmentId;
  private final LocalDateTime createdAt;
  private final ReservationStatus status;

  public Reservation(
    String id,
    String userId,
    String equipmentId,
    LocalDateTime createdAt,
    ReservationStatus status) {
      this.id = Objects.requireNonNull(id);
      this.userId = Objects.requireNonNull(userId);
      this.equipmentId = Objects.requireNonNull(equipmentId);
      this.createdAt = Objects.requireNonNull(createdAt);
      this.status = Objects.requireNonNull(status);
  }

  public String getId() {
    return id;
  }

  public String getUserId() {
    return userId;
  }

  public String getEquipmentId() {
    return equipmentId;
  }

  public LocalDateTime getCreatedAt() {
    return createdAt;
  }

  public ReservationStatus getStatus() {
    return status;
  }
}
