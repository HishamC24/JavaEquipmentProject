package edu.oakland.csi3370.equipment.service;

import edu.oakland.csi3370.equipment.domain.Role;

public class ReservationLimitPolicy {

    private final int studentMaxActive;
    private final int studentLoanDays;
    private final int facultyMaxActive;
    private final int facultyLoanDays;
    private final int staffMaxActive;
    private final int staffLoanDays;

    public ReservationLimitPolicy(int studentMaxActive, int studentLoanDays,
            int facultyMaxActive, int facultyLoanDays,
            int staffMaxActive, int staffLoanDays) {
        this.studentMaxActive = studentMaxActive;
        this.studentLoanDays = studentLoanDays;
        this.facultyMaxActive = facultyMaxActive;
        this.facultyLoanDays = facultyLoanDays;
        this.staffMaxActive = staffMaxActive;
        this.staffLoanDays = staffLoanDays;
    }

    public int getMaxActive(Role role) {
        return switch (role) {
            case STUDENT ->
                studentMaxActive;
            case FACULTY ->
                facultyMaxActive;
            case STAFF ->
                staffMaxActive;
        };
    }

    public int getLoanDays(Role role) {
        return switch (role) {
            case STUDENT ->
                studentLoanDays;
            case FACULTY ->
                facultyLoanDays;
            case STAFF ->
                staffLoanDays;
        };
    }

    public boolean hasReachedLimit(Role role, int activeCount) {
        return activeCount >= getMaxActive(role);
    }
}
