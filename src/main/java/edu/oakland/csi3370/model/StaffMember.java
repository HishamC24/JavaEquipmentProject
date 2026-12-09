package com.csi3370.equipment.domain;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("STAFF")
public class StaffMember extends User {

    protected StaffMember() { }

    public StaffMember(Long userId, String name, String email) {
        super(userId, name, email, Role.STAFF);
    }
}
