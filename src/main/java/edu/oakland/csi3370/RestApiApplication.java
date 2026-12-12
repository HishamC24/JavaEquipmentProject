package edu.oakland.csi3370;

import edu.oakland.csi3370.equipment.repository.DatabaseCheckoutRepository;
import edu.oakland.csi3370.equipment.repository.ICheckoutRepository;
import edu.oakland.csi3370.equipment.repository.IEquipmentRepository;
import edu.oakland.csi3370.equipment.repository.IReservationRepository;
import edu.oakland.csi3370.equipment.repository.InMemoryCheckoutRepository;
import edu.oakland.csi3370.equipment.repository.InMemoryEquipmentRepository;
import edu.oakland.csi3370.equipment.repository.InMemoryReservationRepository;
import edu.oakland.csi3370.equipment.repository.InMemoryUserRepository;
import edu.oakland.csi3370.equipment.service.CheckoutService;
import edu.oakland.csi3370.equipment.service.EquipmentService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.data.jpa.JpaRepositoriesAutoConfiguration;
import org.springframework.boot.autoconfigure.h2.H2ConsoleAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;

/**
 * FR-17: starts the REST API with Spring Boot on http://localhost:8080.
 *
 * Spring creates the controllers and services and injects them through their
 * constructors. The repositories are the same in-memory ones the JavaFX UI uses,
 * loaded with the same sample data, so the database setup is switched off here.
 */
@SpringBootConfiguration
@EnableAutoConfiguration(exclude = {
        DataSourceAutoConfiguration.class,
        HibernateJpaAutoConfiguration.class,
        JpaRepositoriesAutoConfiguration.class,
        H2ConsoleAutoConfiguration.class})
@ComponentScan(basePackages = "edu.oakland.csi3370.equipment",
        excludeFilters = @ComponentScan.Filter(
                type = FilterType.ASSIGNABLE_TYPE, classes = DatabaseCheckoutRepository.class))
public class RestApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(RestApiApplication.class, args);
    }

    @Bean
    public InMemoryUserRepository userRepository() {
        return new InMemoryUserRepository();
    }

    @Bean
    public IEquipmentRepository equipmentRepository() {
        return new InMemoryEquipmentRepository();
    }

    @Bean
    public IReservationRepository reservationRepository() {
        return new InMemoryReservationRepository();
    }

    @Bean
    public ICheckoutRepository checkoutRepository() {
        return new InMemoryCheckoutRepository();
    }

    @Bean
    public CommandLineRunner loadSampleData(InMemoryUserRepository users,
            EquipmentService equipmentService, CheckoutService checkoutService) {
        return args -> EquipmentReservationApplication.loadSampleData(users, equipmentService, checkoutService);
    }
}
