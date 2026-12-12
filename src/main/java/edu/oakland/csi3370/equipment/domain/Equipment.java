package edu.oakland.csi3370.equipment.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "equipment")
public class Equipment {

    @Id
    private Long equipmentId;

    private String name;
    private String type;

    @Enumerated(EnumType.STRING)
    private EquipmentStatus status;

    protected Equipment() {
    }

    public Equipment(Long equipmentId, String name, String type, EquipmentStatus status) {
        this.equipmentId = equipmentId;
        this.name = name;
        this.type = type;
        this.status = status;
    }

    public Long getEquipmentId() {
        return equipmentId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public EquipmentStatus getStatus() {
        return status;
    }

    public void setStatus(EquipmentStatus status) {
        this.status = status;
    }

    public boolean isAvailable() {
        return status == EquipmentStatus.AVAILABLE;
    }
}
