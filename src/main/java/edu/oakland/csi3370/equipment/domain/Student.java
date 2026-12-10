package edu.oakland.csi3370.equipment.domain;

public class Student extends User {

    protected Student() {
    }

    public Student(Long userId, String name, String email) {
        super(userId, name, email, Role.STUDENT);
    }
}
