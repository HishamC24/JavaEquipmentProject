package edu.oakland.csi3370.equipment.domain;

public class StaffMember extends User {

    protected StaffMember() {
    }

    public StaffMember(Long userId, String name, String email) {
        super(userId, name, email, Role.STAFF);
    }
}
