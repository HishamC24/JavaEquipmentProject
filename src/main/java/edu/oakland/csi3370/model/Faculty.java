package com.csi3370.equipment.domain;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("FACULTY")
public class Faculty extends User {

    protected Faculty() { }

    public Faculty(Long userId, String name, String email) {
        super(userId, name, email, Role.FACULTY);
    }
}
