package edu.oakland.csi3370.equipment.repository;

import edu.oakland.csi3370.equipment.domain.Equipment;
import java.util.List;
import java.util.Optional;

public interface IEquipmentRepository {

    Optional<Equipment> findById(Long id);

    Equipment save(Equipment equipment);
    // FR-6: search support
    List<Equipment> findAll();

    List<Equipment> findByType(String type);

    // FR-5: prevent duplicate equipment IDs
    boolean existsById(Long id);
}
