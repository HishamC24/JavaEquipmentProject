package edu.oakland.csi3370.equipment.repository;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import edu.oakland.csi3370.equipment.domain.Checkout;
import edu.oakland.csi3370.equipment.domain.Equipment;
import edu.oakland.csi3370.equipment.domain.EquipmentStatus;
import edu.oakland.csi3370.equipment.domain.Faculty;
import edu.oakland.csi3370.equipment.domain.Reservation;
import edu.oakland.csi3370.equipment.domain.Student;

class InMemoryRepositoriesTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 11);

    private final Student alice = new Student(1L, "Alice", "alice@u.edu");
    private final Faculty bob = new Faculty(2L, "Bob", "bob@u.edu");
    private final Equipment laptop = new Equipment(101L, "Dell", "Laptop", EquipmentStatus.AVAILABLE);
    private final Equipment camera = new Equipment(102L, "Canon", "Camera", EquipmentStatus.AVAILABLE);

    @Test
    void equipmentRepository_savesFindsAndFiltersByType() {
        InMemoryEquipmentRepository repo = new InMemoryEquipmentRepository();

        repo.save(laptop);
        repo.save(camera);

        assertSame(laptop, repo.findById(101L).orElseThrow());
        assertTrue(repo.findById(999L).isEmpty());
        assertTrue(repo.existsById(102L));
        assertFalse(repo.existsById(999L));
        assertEquals(List.of(laptop, camera), repo.findAll());
        assertEquals(List.of(laptop), repo.findByType("LAPTOP"));
        assertTrue(repo.findByType("Mic").isEmpty());
    }

    @Test
    void equipmentRepository_saveSameIdReplacesItem() {
        InMemoryEquipmentRepository repo = new InMemoryEquipmentRepository();
        repo.save(laptop);
        Equipment renamed = new Equipment(101L, "Dell XPS", "Laptop", EquipmentStatus.MAINTENANCE);

        repo.save(renamed);

        assertEquals(1, repo.findAll().size());
        assertSame(renamed, repo.findById(101L).orElseThrow());
    }

    @Test
    void reservationRepository_assignsIdsAndFindsOnlyActive() {
        InMemoryReservationRepository repo = new InMemoryReservationRepository();
        Reservation first = repo.save(new Reservation(alice, laptop, TODAY));
        Reservation second = repo.save(new Reservation(bob, camera, TODAY));

        assertEquals(1L, first.getReservationId());
        assertEquals(2L, second.getReservationId());
        assertSame(first, repo.findActiveByEquipmentId(101L).orElseThrow());
        assertSame(second, repo.findById(2L).orElseThrow());
        assertTrue(repo.findById(99L).isEmpty());
        assertEquals(List.of(first), repo.findActiveByUserId(1L));

        first.cancel();
        repo.save(first);

        assertEquals(1L, first.getReservationId());
        assertTrue(repo.findActiveByEquipmentId(101L).isEmpty());
        assertTrue(repo.findActiveByUserId(1L).isEmpty());
        assertEquals(List.of(second), repo.findActiveByUserId(2L));
    }

    @Test
    void checkoutRepository_assignsIdsAndFindsOnlyActive() {
        InMemoryCheckoutRepository repo = new InMemoryCheckoutRepository();
        Checkout checkout = repo.save(new Checkout(alice, laptop, TODAY, TODAY.plusDays(7)));

        assertEquals(1L, checkout.getCheckoutId());
        assertSame(checkout, repo.findById(1L).orElseThrow());
        assertTrue(repo.findById(2L).isEmpty());
        assertEquals(List.of(checkout), repo.findActiveByUserId(1L));

        checkout.markReturned(TODAY.plusDays(1));
        repo.save(checkout);

        assertTrue(repo.findActiveByUserId(1L).isEmpty());
        assertEquals(1L, checkout.getCheckoutId());
    }

    @Test
    void userRepository_addsAndFindsUsers() {
        InMemoryUserRepository repo = new InMemoryUserRepository();

        repo.add(alice);
        repo.add(bob);

        assertSame(alice, repo.findById(1L).orElseThrow());
        assertTrue(repo.findById(3L).isEmpty());
        assertEquals(List.of(alice, bob), repo.findAll());
    }
}
