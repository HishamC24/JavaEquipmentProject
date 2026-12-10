package edu.oakland.csi3370.service;

import edu.oakland.csi3370.exception.UnauthorizedActionException;
import edu.oakland.csi3370.model.Equipment;
import edu.oakland.csi3370.model.EquipmentStatus;
import edu.oakland.csi3370.model.Role;
import edu.oakland.csi3370.model.User;
import edu.oakland.csi3370.repository.IEquipmentRepository;
import edu.oakland.csi3370.repository.IUserRepository;
import java.util.NoSuchElementException;
import java.util.Objects;


public class EquipmentAdminService {
  private final IEquipmentRepository equipmentRepository;
  private final IUserRepository userRepository;

  public EquipmentAdminService(
      IEquipmentRepository equipmentRepository,
      IUserRepository userRepository) {
    this.equipmentRepository = Objects.requireNonNull(equipmentRepository);
    this.userRepository = Objects.requireNonNull(userRepository);
  }

  public Equipment addEquipment(
      String staffUserId,
      String equipmentId,
      String name,
      String type,
      EquipmentStatus status) {
    requireStaff(staffUserId);
    requireText(equipmentId, "Equipment id");
    requireText(name, "Equipment name");
    requireText(type, "Equipment type");
    Objects.requireNonNull(status, "Equipment status cannot be null");

    if (equipmentRepository.existsById(equipmentId)) {
      throw new IllegalStateException("Equipment already exists: " + equipmentId);
    }

    Equipment equipment = new Equipment(
        equipmentId.trim(),
        name.trim(),
        type.trim(),
        status,
        status == EquipmentStatus.AVAILABLE);
    return equipmentRepository.save(equipment);
  }

  public Equipment updateEquipment(
      String staffUserId,
      String equipmentId,
      String name,
      String type,
      EquipmentStatus status) {
    requireStaff(staffUserId);
    requireText(name, "Equipment name");
    requireText(type, "Equipment type");
    Objects.requireNonNull(status, "Equipment status cannot be null");

    Equipment existing = equipmentRepository.findById(equipmentId)
        .orElseThrow(() -> new NoSuchElementException("Equipment not found: " + equipmentId));

    Equipment updated = new Equipment(
        existing.getId(),
        name.trim(),
        type.trim(),
        status,
        status == EquipmentStatus.AVAILABLE);
    return equipmentRepository.save(updated);
  }

  private void requireStaff(String userId) {
    User user = userRepository.findById(userId)
        .orElseThrow(() -> new NoSuchElementException("User not found: " + userId));
    if (user.getRole() != Role.STAFF) {
      throw new UnauthorizedActionException(
        "Only staff can manage equipment. User " + userId + " has role " + user.getRole());
    }
  }

  private static void requireText(String value, String fieldName) {
    if (value == null || value.isBlank()) {
      throw new IllegalArgumentException(fieldName + " cannot be null or blank");
    }
  }
}
