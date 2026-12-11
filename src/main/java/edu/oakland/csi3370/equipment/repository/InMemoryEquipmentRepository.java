package edu.oakland.csi3370.equipment.repository;

import edu.oakland.csi3370.equipment.domain.Equipment;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Keeps equipment in memory while the application runs.
 */
public class InMemoryEquipmentRepository implements IEquipmentRepository {

    private final Map<Long, Equipment> equipmentById = new LinkedHashMap<>();

    @Override
    public Optional<Equipment> findById(Long id) {
        return Optional.ofNullable(equipmentById.get(id));
    }

    @Override
    public Equipment save(Equipment equipment) {
        equipmentById.put(equipment.getEquipmentId(), equipment);
        return equipment;
    }

    @Override
    public List<Equipment> findAll() {
        return new ArrayList<>(equipmentById.values());
    }

    @Override
    public List<Equipment> findByType(String type) {
        return equipmentById.values().stream()
                .filter(e -> e.getType() != null && e.getType().equalsIgnoreCase(type))
                .toList();
    }

    @Override
    public boolean existsById(Long id) {
        return equipmentById.containsKey(id);
    }
}
