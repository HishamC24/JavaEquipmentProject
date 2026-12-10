package edu.oakland.csi3370.equipment.repository;

import edu.oakland.csi3370.equipment.domain.Equipment;
import java.util.Optional;

public interface IEquipmentRepository {

    Optional<Equipment> findById(Long id);

    Equipment save(Equipment equipment);
}
