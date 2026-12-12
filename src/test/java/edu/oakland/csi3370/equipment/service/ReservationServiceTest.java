package edu.oakland.csi3370.equipment.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import edu.oakland.csi3370.equipment.domain.Checkout;
import edu.oakland.csi3370.equipment.domain.Equipment;
import edu.oakland.csi3370.equipment.domain.EquipmentStatus;
import edu.oakland.csi3370.equipment.domain.Reservation;
import edu.oakland.csi3370.equipment.domain.ReservationStatus;
import edu.oakland.csi3370.equipment.domain.Student;
import edu.oakland.csi3370.equipment.exception.BusinessRuleException;
import edu.oakland.csi3370.equipment.exception.ResourceNotFoundException;
import edu.oakland.csi3370.equipment.notification.INotificationService;
import edu.oakland.csi3370.equipment.repository.ICheckoutRepository;
import edu.oakland.csi3370.equipment.repository.IEquipmentRepository;
import edu.oakland.csi3370.equipment.repository.IReservationRepository;
import edu.oakland.csi3370.equipment.repository.IUserRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import edu.oakland.csi3370.equipment.exception.UnauthorizedOperationException;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    private static final Long USER_ID = 10L;
    private static final Long EQUIPMENT_ID = 101L;
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 11);

    @Mock
    private IReservationRepository reservationRepository;
    @Mock
    private IEquipmentRepository equipmentRepository;
    @Mock
    private IUserRepository userRepository;
    @Mock
    private ICheckoutRepository checkoutRepository;
    @Mock
    private INotificationService notificationService;

    private ReservationService reservationService;
    private Student student;

    @BeforeEach
    void setUp() {
        Clock fixedClock = Clock.fixed(Instant.parse("2026-12-11T15:00:00Z"), ZoneId.of("UTC"));
        // Student limit = 3 active reservations/checkouts
        ReservationLimitPolicy policy = new ReservationLimitPolicy(3, 7, 5, 14, 10, 14);
        reservationService = new ReservationService(reservationRepository, equipmentRepository,
                userRepository, checkoutRepository, notificationService, policy, fixedClock);
        student = new Student(USER_ID, "Stu Dent", "stu@oakland.edu");
    }

    // Real objects instead of Mockito mocks: Mockito can't mock classes on Java 24.
    private Checkout someCheckout() {
        Equipment other = new Equipment(900L, "Other", "Camera", EquipmentStatus.CHECKED_OUT);
        return new Checkout(student, other, TODAY, TODAY.plusDays(7));
    }

    private Reservation someReservation() {
        Equipment other = new Equipment(901L, "Other", "Mic", EquipmentStatus.RESERVED);
        return new Reservation(student, other, TODAY);
    }

    @Test
    void createReservation_availableEquipmentBelowLimit_createsReservation() {
        // Arrange
        Equipment equipment = new Equipment(EQUIPMENT_ID, "Dell", "Laptop", EquipmentStatus.AVAILABLE);
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(student));
        when(equipmentRepository.findById(EQUIPMENT_ID)).thenReturn(Optional.of(equipment));
        when(reservationRepository.findActiveByEquipmentId(EQUIPMENT_ID)).thenReturn(Optional.empty());
        when(checkoutRepository.findActiveByUserId(USER_ID)).thenReturn(List.of());
        when(reservationRepository.findActiveByUserId(USER_ID)).thenReturn(List.of());
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        Reservation result = reservationService.createReservation(USER_ID, EQUIPMENT_ID);

        // Assert
        assertSame(student, result.getUser());
        assertSame(equipment, result.getEquipment());
        assertEquals(TODAY, result.getReservationDate());
        assertEquals(ReservationStatus.ACTIVE, result.getStatus());
        assertEquals(EquipmentStatus.RESERVED, equipment.getStatus());
        verify(reservationRepository).save(any(Reservation.class));
        verify(equipmentRepository).save(equipment);
        verify(notificationService).notifyReservationCreated(student, result);
    }

    @Test
    void createReservation_oneBelowLimit_succeeds() {
        Equipment equipment = new Equipment(EQUIPMENT_ID, "Dell", "Laptop", EquipmentStatus.AVAILABLE);
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(student));
        when(equipmentRepository.findById(EQUIPMENT_ID)).thenReturn(Optional.of(equipment));
        when(reservationRepository.findActiveByEquipmentId(EQUIPMENT_ID)).thenReturn(Optional.empty());
        when(checkoutRepository.findActiveByUserId(USER_ID)).thenReturn(List.of(someCheckout()));
        when(reservationRepository.findActiveByUserId(USER_ID)).thenReturn(List.of(someReservation()));
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(inv -> inv.getArgument(0));

        Reservation result = reservationService.createReservation(USER_ID, EQUIPMENT_ID);

        assertEquals(ReservationStatus.ACTIVE, result.getStatus());
    }

    @Test
    void createReservation_checkedOutEquipment_isRejected() {
        Equipment equipment = new Equipment(EQUIPMENT_ID, "Dell", "Laptop", EquipmentStatus.CHECKED_OUT);
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(student));
        when(equipmentRepository.findById(EQUIPMENT_ID)).thenReturn(Optional.of(equipment));

        assertThrows(BusinessRuleException.class,
                () -> reservationService.createReservation(USER_ID, EQUIPMENT_ID));
        assertEquals(EquipmentStatus.CHECKED_OUT, equipment.getStatus());
        verify(reservationRepository, never()).save(any());
        verify(notificationService, never()).notifyReservationCreated(any(), any());
        verify(equipmentRepository, never()).save(any());
    }

    @Test
    void createReservation_alreadyReservedEquipment_isRejected() {
        Equipment equipment = new Equipment(EQUIPMENT_ID, "Dell", "Laptop", EquipmentStatus.RESERVED);
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(student));
        when(equipmentRepository.findById(EQUIPMENT_ID)).thenReturn(Optional.of(equipment));

        assertThrows(BusinessRuleException.class,
                () -> reservationService.createReservation(USER_ID, EQUIPMENT_ID));
        verify(reservationRepository, never()).save(any());
        verify(notificationService, never()).notifyReservationCreated(any(), any());
    }

    @Test
    void createReservation_maintenanceEquipment_isRejected() {
        Equipment equipment = new Equipment(EQUIPMENT_ID, "Dell", "Laptop", EquipmentStatus.MAINTENANCE);
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(student));
        when(equipmentRepository.findById(EQUIPMENT_ID)).thenReturn(Optional.of(equipment));

        assertThrows(BusinessRuleException.class,
                () -> reservationService.createReservation(USER_ID, EQUIPMENT_ID));
        verify(reservationRepository, never()).save(any());
        verify(notificationService, never()).notifyReservationCreated(any(), any());
    }

    @Test
    void createReservation_availableButHasActiveReservation_isRejected() {
        Equipment equipment = new Equipment(EQUIPMENT_ID, "Dell", "Laptop", EquipmentStatus.AVAILABLE);
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(student));
        when(equipmentRepository.findById(EQUIPMENT_ID)).thenReturn(Optional.of(equipment));
        when(reservationRepository.findActiveByEquipmentId(EQUIPMENT_ID))
                .thenReturn(Optional.of(someReservation()));

        assertThrows(BusinessRuleException.class,
                () -> reservationService.createReservation(USER_ID, EQUIPMENT_ID));
        assertEquals(EquipmentStatus.AVAILABLE, equipment.getStatus());
        verify(reservationRepository, never()).save(any());
        verify(notificationService, never()).notifyReservationCreated(any(), any());
    }

    @Test
    void createReservation_limitReached_isRejected() {
        Equipment equipment = new Equipment(EQUIPMENT_ID, "Dell", "Laptop", EquipmentStatus.AVAILABLE);
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(student));
        when(equipmentRepository.findById(EQUIPMENT_ID)).thenReturn(Optional.of(equipment));
        when(reservationRepository.findActiveByEquipmentId(EQUIPMENT_ID)).thenReturn(Optional.empty());
        when(checkoutRepository.findActiveByUserId(USER_ID))
                .thenReturn(List.of(someCheckout(), someCheckout()));
        when(reservationRepository.findActiveByUserId(USER_ID)).thenReturn(List.of(someReservation()));

        assertThrows(BusinessRuleException.class,
                () -> reservationService.createReservation(USER_ID, EQUIPMENT_ID));
        assertEquals(EquipmentStatus.AVAILABLE, equipment.getStatus());
        verify(reservationRepository, never()).save(any());
        verify(notificationService, never()).notifyReservationCreated(any(), any());
        verify(equipmentRepository, never()).save(any());
    }

    @Test
    void createReservation_unknownUser_throwsNotFound() {
        when(userRepository.findById(USER_ID)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> reservationService.createReservation(USER_ID, EQUIPMENT_ID));
        verify(equipmentRepository, never()).findById(any());
    }

    @Test
    void createReservation_unknownEquipment_throwsNotFound() {
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(student));
        when(equipmentRepository.findById(EQUIPMENT_ID)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> reservationService.createReservation(USER_ID, EQUIPMENT_ID));
        verify(reservationRepository, never()).save(any());
        verify(notificationService, never()).notifyReservationCreated(any(), any());
    }

    @Test
    void getUserReservations_returnsActiveReservationsFromRepository() {
        Equipment equipment = new Equipment(EQUIPMENT_ID, "Dell", "Laptop", EquipmentStatus.RESERVED);
        Reservation reservation = new Reservation(student, equipment, TODAY);
        when(reservationRepository.findActiveByUserId(USER_ID)).thenReturn(List.of(reservation));

        List<Reservation> result = reservationService.getUserReservations(USER_ID);

        assertEquals(List.of(reservation), result);
        verify(reservationRepository).findActiveByUserId(USER_ID);
    }

@Test
void cancelReservation_success() {
    Reservation reservation = someReservation();

    when(reservationRepository.findById(1L))
            .thenReturn(Optional.of(reservation));
    when(reservationRepository.save(reservation))
            .thenReturn(reservation);

    Reservation result =
            reservationService.cancelReservation(USER_ID, 1L);

    assertEquals(ReservationStatus.CANCELLED, result.getStatus());
    assertEquals(EquipmentStatus.AVAILABLE,
            result.getEquipment().getStatus());

    verify(reservationRepository).save(reservation);
    verify(equipmentRepository).save(reservation.getEquipment());
}

@Test
void cancelReservation_wrongUser_isRejected() {
    Reservation reservation = someReservation();

    when(reservationRepository.findById(1L))
            .thenReturn(Optional.of(reservation));

    assertThrows(UnauthorizedOperationException.class,
            () -> reservationService.cancelReservation(99L, 1L));

    assertEquals(ReservationStatus.ACTIVE, reservation.getStatus());
    verify(reservationRepository, never()).save(any());
    verify(equipmentRepository, never()).save(any());
}

@Test
void cancelReservation_inactive_isRejected() {
    Reservation reservation = someReservation();
    reservation.fulfill();
    reservation.getEquipment().setStatus(EquipmentStatus.CHECKED_OUT);

    when(reservationRepository.findById(1L))
            .thenReturn(Optional.of(reservation));

    assertThrows(BusinessRuleException.class,
            () -> reservationService.cancelReservation(USER_ID, 1L));

    assertEquals(ReservationStatus.FULFILLED, reservation.getStatus());
    assertEquals(EquipmentStatus.CHECKED_OUT,
            reservation.getEquipment().getStatus());

    verify(reservationRepository, never()).save(any());
    verify(equipmentRepository, never()).save(any());
}

}