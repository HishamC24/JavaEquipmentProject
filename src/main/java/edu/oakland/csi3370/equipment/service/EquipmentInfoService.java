package edu.oakland.csi3370.equipment.service;

import java.util.NoSuchElementException;
import java.util.Objects;

import org.springframework.stereotype.Service;

import edu.oakland.csi3370.equipment.domain.Equipment;
import edu.oakland.csi3370.equipment.domain.EquipmentStatus;
import edu.oakland.csi3370.equipment.repository.IEquipmentRepository;

@Service
public class EquipmentInfoService {

    private final IEquipmentRepository equipmentRepository;

    public EquipmentInfoService(IEquipmentRepository equipmentRepository) {
        this.equipmentRepository = Objects.requireNonNull(equipmentRepository);
    }

    public Equipment getEquipment(Long equipmentId) {
        return equipmentRepository.findById(equipmentId)
                .orElseThrow(() -> new NoSuchElementException("Equipment not found: " + equipmentId));
    }

    public EquipmentStatus getEquipmentStatus(Long equipmentId) {
        return getEquipment(equipmentId).getStatus();
    }

    public boolean isEquipmentAvailable(Long equipmentId) {
        return getEquipment(equipmentId).isAvailable();
    }

    public EquipmentStatus parseStatus(String rawStatus) {
        if (rawStatus == null || rawStatus.isBlank()) {
            throw new IllegalArgumentException("Equipment status cannot be null or blank");
        }
        return EquipmentStatus.valueOf(rawStatus.trim().toUpperCase());
    }
}
