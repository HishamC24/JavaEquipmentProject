package edu.oakland.csi3370.equipment.service;

import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CheckoutConfiguration {

    @Bean
    public Clock clock() {
        return Clock.systemDefaultZone();
    }

    @Bean
    public ReservationLimitPolicy reservationLimitPolicy() {
        return new ReservationLimitPolicy(3, 7, 5, 14, 10, 14);
    }
}