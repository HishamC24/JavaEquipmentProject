package edu.oakland.csi3370.equipment.repository;

import java.util.List;
import java.util.Optional;

import edu.oakland.csi3370.equipment.domain.Equipment;

public interface IEquipmentRepository {

    Optional<Equipment> findById(Long id);

    Equipment save(Equipment equipment);

    List<Equipment> findAll();

    List<Equipment> findByType(String type);

    boolean existsById(Long id);
}
