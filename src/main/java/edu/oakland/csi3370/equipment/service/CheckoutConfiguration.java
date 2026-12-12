package edu.oakland.csi3370.equipment.service;

import java.time.Clock;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CheckoutConfiguration {

    @Bean
    public Clock clock() {
        return Clock.systemDefaultZone();
    }

    @Bean
    public ReservationLimitPolicy reservationLimitPolicy(
            @Value("${equipment.student.max-active:3}") int studentMax,
            @Value("${equipment.student.loan-days:7}") int studentDays,
            @Value("${equipment.faculty.max-active:5}") int facultyMax,
            @Value("${equipment.faculty.loan-days:14}") int facultyDays,
            @Value("${equipment.staff.max-active:10}") int staffMax,
            @Value("${equipment.staff.loan-days:14}") int staffDays) {

        return new ReservationLimitPolicy(
                studentMax, studentDays,
                facultyMax, facultyDays,
                staffMax, staffDays);
    }
}
