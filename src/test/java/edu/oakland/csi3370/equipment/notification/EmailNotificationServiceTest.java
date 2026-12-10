package edu.oakland.csi3370.equipment.notification;

import static org.junit.jupiter.api.Assertions.*;

import edu.oakland.csi3370.equipment.domain.*;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class EmailNotificationServiceTest {

    private final EmailNotificationService service = new EmailNotificationService();
    private final Student student = new Student(1L, "Alice", "alice@u.edu");
    private final Equipment laptop = new Equipment(101L, "Dell Laptop", "LAPTOP", EquipmentStatus.RESERVED);
    private final LocalDate today = LocalDate.of(2026, 12, 7);

    @Test
    void reservationMessage_containsEquipmentNameAndUser() {
        String message = service.reservationMessage(student, new Reservation(student, laptop, today));

        assertTrue(message.contains("Dell Laptop"));
        assertTrue(message.contains("Alice"));
    }

    @Test
    void checkoutMessage_containsEquipmentNameAndDueDate() {
        Checkout checkout = new Checkout(student, laptop, today, today.plusDays(7));

        String message = service.checkoutMessage(student, checkout);

        assertTrue(message.contains("Dell Laptop"));
        assertTrue(message.contains("2026-12-14"));
    }

    @Test
    void notifyMethods_doNotThrow() {
        assertDoesNotThrow(() -> service.notifyReservationCreated(student, new Reservation(student, laptop, today)));
        assertDoesNotThrow(() -> service.notifyCheckoutCompleted(student,
                new Checkout(student, laptop, today, today.plusDays(7))));
    }
}
