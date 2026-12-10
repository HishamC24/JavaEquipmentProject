package edu.oakland.csi3370.equipment.domain;

public class Faculty extends User {

    protected Faculty() {
    }

    public Faculty(Long userId, String name, String email) {
        super(userId, name, email, Role.FACULTY);
    }
}
