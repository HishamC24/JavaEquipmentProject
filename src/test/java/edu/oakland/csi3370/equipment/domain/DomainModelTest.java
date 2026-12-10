package edu.oakland.csi3370.equipment.domain;

import static org.junit.jupiter.api.Assertions.*;

import edu.oakland.csi3370.equipment.exception.BusinessRuleException;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class DomainModelTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 7);

    private final Student student = new Student(1L, "Alice", "alice@u.edu");
    private final Equipment laptop = new Equipment(101L, "Laptop", "LAPTOP", EquipmentStatus.AVAILABLE);

    @Test
    void usersExposeTheirRoleAndDetails() {
        assertEquals(Role.STUDENT, student.getRole());
        assertEquals(Role.FACULTY, new Faculty(2L, "Bob", "b@u.edu").getRole());
        User staff = new StaffMember(3L, "Carol", "c@u.edu");
        assertEquals(Role.STAFF, staff.getRole());
        assertEquals(3L, staff.getUserId());
        assertEquals("Carol", staff.getName());
        assertEquals("c@u.edu", staff.getEmail());
    }

    @Test
    void equipmentAvailabilityFollowsStatus() {
        assertTrue(laptop.isAvailable());
        laptop.setStatus(EquipmentStatus.RESERVED);
        assertFalse(laptop.isAvailable());
        laptop.setName("New");
        laptop.setType("T");
        assertEquals(101L, laptop.getEquipmentId());
        assertEquals("New", laptop.getName());
        assertEquals("T", laptop.getType());
    }

    @Test
    void reservationLifecycle_activeThenCancelled() {
        Reservation r = new Reservation(student, laptop, TODAY);
        assertTrue(r.isActive());
        assertSame(student, r.getUser());
        assertSame(laptop, r.getEquipment());
        assertEquals(TODAY, r.getReservationDate());
        assertNull(r.getReservationId());

        r.cancel();

        assertEquals(ReservationStatus.CANCELLED, r.getStatus());
        assertThrows(BusinessRuleException.class, r::cancel);
        assertThrows(BusinessRuleException.class, r::fulfill);
    }

    @Test
    void reservation_canBeFulfilledOnce() {
        Reservation r = new Reservation(student, laptop, TODAY);
        r.fulfill();
        assertEquals(ReservationStatus.FULFILLED, r.getStatus());
        assertThrows(BusinessRuleException.class, r::fulfill);
    }

    @Test
    void checkout_storesDatesAndIsActiveUntilReturned() {
        Checkout c = new Checkout(student, laptop, TODAY, TODAY.plusDays(7));

        assertEquals(TODAY, c.getCheckoutDate());
        assertEquals(TODAY.plusDays(7), c.getDueDate());
        assertSame(student, c.getUser());
        assertSame(laptop, c.getEquipment());
        assertNull(c.getCheckoutId());
        assertTrue(c.isActive());
        assertNull(c.getReturnDate());
    }

    @Test
    void checkout_dueDateBeforeCheckoutDate_isRejected() {
        assertThrows(BusinessRuleException.class,
                () -> new Checkout(student, laptop, TODAY, TODAY.minusDays(1)));
    }

    @Test
    void checkout_markReturned_recordsDateAndCannotBeRepeated() {
        Checkout c = new Checkout(student, laptop, TODAY, TODAY.plusDays(7));

        c.markReturned(TODAY.plusDays(2));

        assertEquals(TODAY.plusDays(2), c.getReturnDate());
        assertFalse(c.isActive());
        assertThrows(BusinessRuleException.class, () -> c.markReturned(TODAY.plusDays(3)));
    }

    @Test
    void checkout_returnBeforeCheckoutDate_isRejected() {
        Checkout c = new Checkout(student, laptop, TODAY, TODAY.plusDays(7));
        assertThrows(BusinessRuleException.class, () -> c.markReturned(TODAY.minusDays(1)));
        assertTrue(c.isActive());
    }

    @Test
    void checkout_overdueOnlyWhenActiveAndPastDueDate() {
        Checkout c = new Checkout(student, laptop, TODAY, TODAY.plusDays(7));
        assertFalse(c.isOverdue(TODAY.plusDays(7)));
        assertTrue(c.isOverdue(TODAY.plusDays(8)));
        c.markReturned(TODAY.plusDays(8));
        assertFalse(c.isOverdue(TODAY.plusDays(30)));
    }
}
