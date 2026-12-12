package edu.oakland.csi3370.equipment.service;

import edu.oakland.csi3370.equipment.domain.Equipment;
import edu.oakland.csi3370.equipment.domain.EquipmentStatus;
import edu.oakland.csi3370.equipment.domain.Role;
import edu.oakland.csi3370.equipment.domain.User;
import edu.oakland.csi3370.equipment.dto.EquipmentAvailability;
import edu.oakland.csi3370.equipment.exception.BusinessRuleException;
import edu.oakland.csi3370.equipment.exception.ResourceNotFoundException;
import edu.oakland.csi3370.equipment.exception.UnauthorizedOperationException;
import edu.oakland.csi3370.equipment.repository.IEquipmentRepository;
import edu.oakland.csi3370.equipment.repository.IUserRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * FR-5 Equipment Administration, FR-6 Search Equipment, FR-7 View Availability.
 */
@Service
public class EquipmentService {

    private final IEquipmentRepository equipmentRepository;
    private final IUserRepository userRepository;

    public EquipmentService(IEquipmentRepository equipmentRepository, IUserRepository userRepository) {
        this.equipmentRepository = equipmentRepository;
        this.userRepository = userRepository;
    }

    // ---------------------------------------------------------------- FR-5

    @Transactional
    public Equipment addEquipment(Long staffId, Long equipmentId, String name, String type,
            EquipmentStatus status) {
        requireStaff(staffId);
        if (equipmentId == null) {
            throw new BusinessRuleException("Equipment id is required");
        }
        if (equipmentRepository.existsById(equipmentId)) {
            throw new BusinessRuleException("Equipment " + equipmentId + " already exists");
        }
        requireText(name, "name");
        requireText(type, "type");

        EquipmentStatus initialStatus = (status == null) ? EquipmentStatus.AVAILABLE : status;
        requireAdminSettableStatus(initialStatus);

        Equipment equipment = new Equipment(equipmentId, name.trim(), type.trim(), initialStatus);
        return equipmentRepository.save(equipment);
    }

    /**
     * Updates the fields that are not null. Staff may only move equipment between
     * AVAILABLE and MAINTENANCE; RESERVED and CHECKED_OUT are controlled by the
     * reservation and checkout workflows so their records stay consistent (NFR-5).
     */
    @Transactional
    public Equipment updateEquipment(Long staffId, Long equipmentId, String name, String type,
            EquipmentStatus status) {
        requireStaff(staffId);
        Equipment equipment = getEquipment(equipmentId);

        if (name != null) {
            requireText(name, "name");
            equipment.setName(name.trim());
        }
        if (type != null) {
            requireText(type, "type");
            equipment.setType(type.trim());
        }
        if (status != null && status != equipment.getStatus()) {
            requireAdminSettableStatus(status);
            EquipmentStatus current = equipment.getStatus();
            if (current == EquipmentStatus.RESERVED || current == EquipmentStatus.CHECKED_OUT) {
                throw new BusinessRuleException("Cannot change status of equipment " + equipmentId
                        + " while it is " + current);
            }
            equipment.setStatus(status);
        }
        return equipmentRepository.save(equipment);
    }

    // ---------------------------------------------------------------- FR-6

    /**
     * @param type          optional equipment type filter (case-insensitive); null/blank = all types
     * @param availableOnly when true, only AVAILABLE equipment is returned
     */
    @Transactional(readOnly = true)
    public List<Equipment> searchEquipment(String type, boolean availableOnly) {
        List<Equipment> results = (type == null || type.isBlank())
                ? equipmentRepository.findAll()
                : equipmentRepository.findByType(type.trim());
        if (!availableOnly) {
            return results;
        }
        return results.stream()
                .filter(Equipment::isAvailable)
                .toList();
    }

    @Transactional(readOnly = true)
    public Equipment getEquipment(Long equipmentId) {
        return equipmentRepository.findById(equipmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Equipment " + equipmentId + " not found"));
    }

    // ---------------------------------------------------------------- FR-7

    @Transactional(readOnly = true)
    public EquipmentAvailability getAvailability(Long equipmentId) {
        Equipment equipment = getEquipment(equipmentId);
        boolean available = equipment.isAvailable();
        return new EquipmentAvailability(
                equipment.getEquipmentId(),
                equipment.getName(),
                equipment.getType(),
                equipment.getStatus(),
                available,
                available,
                availabilityMessage(equipment.getStatus()));
    }

    private String availabilityMessage(EquipmentStatus status) {
        return switch (status) {
            case AVAILABLE -> "Available for reservation or checkout";
            case RESERVED -> "Reserved; only the reserving user can check it out";
            case CHECKED_OUT -> "Currently checked out";
            case MAINTENANCE -> "Under maintenance";
        };
    }

    // ---------------------------------------------------------------- helpers

    private void requireStaff(Long staffId) {
        User staff = userRepository.findById(staffId)
                .orElseThrow(() -> new ResourceNotFoundException("User " + staffId + " not found"));
        if (staff.getRole() != Role.STAFF) {
            throw new UnauthorizedOperationException("Only staff/administrators may perform this operation");
        }
    }

    private void requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new BusinessRuleException("Equipment " + field + " is required");
        }
    }

    private void requireAdminSettableStatus(EquipmentStatus status) {
        if (status != EquipmentStatus.AVAILABLE && status != EquipmentStatus.MAINTENANCE) {
            throw new BusinessRuleException("Staff may only set status to AVAILABLE or MAINTENANCE, not "
                    + status);
        }
    }
}
