package com.csi3370.equipment.domain;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("STUDENT")
public class Student extends User {

    protected Student() { }

    public Student(Long userId, String name, String email) {
        super(userId, name, email, Role.STUDENT);
    }
}
