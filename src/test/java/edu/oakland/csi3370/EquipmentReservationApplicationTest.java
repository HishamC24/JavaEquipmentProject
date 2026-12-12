package edu.oakland.csi3370;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import edu.oakland.csi3370.equipment.domain.EquipmentStatus;
import edu.oakland.csi3370.equipment.domain.Reservation;
import edu.oakland.csi3370.equipment.exception.BusinessRuleException;

/**
 * Checks that the hand-wired objects work together end to end (in memory, no
 * database).
 */
class EquipmentReservationApplicationTest {

    private final EquipmentReservationApplication app = EquipmentReservationApplication.withSampleData();

    @Test
    void sampleData_isLoaded() {
        assertEquals(3, app.getUsers().size());
        assertEquals(8, app.getEquipmentService().searchEquipment(null, false).size());
        assertEquals(3, app.getEquipmentService().searchEquipment(null, true).size());
        assertEquals(2, app.getCheckoutService().getUserCheckouts(EquipmentReservationApplication.SAMPLE_STUDENT_ID).size());
        assertEquals(EquipmentStatus.CHECKED_OUT, app.getEquipmentService().getEquipment(107L).getStatus());
    }

    @Test
    void studentCanReserveAvailableItem_thenItIsNoLongerAvailable() {
        Reservation reservation = app.getReservationService()
                .createReservation(EquipmentReservationApplication.SAMPLE_STUDENT_ID, 101L);

        assertNotNull(reservation.getReservationId());
        assertFalse(app.getEquipmentService().getAvailability(101L).availableForReservation());
        assertEquals(1, app.getReservationService()
                .getUserReservations(EquipmentReservationApplication.SAMPLE_STUDENT_ID).size());
    }

    @Test
    void studentLimitOfThreeIsEnforced() {
        // Sample student already has 2 checkouts; student limit is 3.
        app.getReservationService().createReservation(EquipmentReservationApplication.SAMPLE_STUDENT_ID, 101L);

        assertThrows(BusinessRuleException.class, () -> app.getReservationService()
                .createReservation(EquipmentReservationApplication.SAMPLE_STUDENT_ID, 103L));
        assertTrue(app.getEquipmentService().getAvailability(103L).availableForReservation());
    }

    @Test
    void reservedItemCanBeCheckedOutByTheSameUser() {
        app.getReservationService().createReservation(EquipmentReservationApplication.SAMPLE_FACULTY_ID, 105L);

        app.getCheckoutService().checkoutEquipment(EquipmentReservationApplication.SAMPLE_STAFF_ID,
                EquipmentReservationApplication.SAMPLE_FACULTY_ID, 105L);

        assertEquals(EquipmentStatus.CHECKED_OUT, app.getEquipmentService().getEquipment(105L).getStatus());
        assertTrue(app.getReservationService()
                .getUserReservations(EquipmentReservationApplication.SAMPLE_FACULTY_ID).isEmpty());
    }
}
