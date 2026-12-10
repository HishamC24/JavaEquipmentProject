package edu.oakland.csi3370.equipment.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import edu.oakland.csi3370.equipment.domain.*;
import edu.oakland.csi3370.equipment.exception.*;
import edu.oakland.csi3370.equipment.notification.INotificationService;
import edu.oakland.csi3370.equipment.repository.*;
import java.time.*;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CheckoutServiceTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 7);

    @Mock
    private ICheckoutRepository checkoutRepository;
    @Mock
    private IEquipmentRepository equipmentRepository;
    @Mock
    private IReservationRepository reservationRepository;
    @Mock
    private IUserRepository userRepository;
    @Mock
    private INotificationService notificationService;

    private CheckoutService service;
    private Student student;
    private Faculty faculty;
    private StaffMember staff;
    private Equipment laptop;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(TODAY.atStartOfDay().toInstant(ZoneOffset.UTC), ZoneOffset.UTC);
        ReservationLimitPolicy policy = new ReservationLimitPolicy(3, 7, 5, 14, 10, 14);
        service = new CheckoutService(checkoutRepository, equipmentRepository, reservationRepository,
                userRepository, notificationService, policy, clock);

        student = new Student(1L, "Alice", "alice@u.edu");
        faculty = new Faculty(2L, "Bob", "bob@u.edu");
        staff = new StaffMember(3L, "Carol", "carol@u.edu");
        laptop = new Equipment(101L, "Laptop", "LAPTOP", EquipmentStatus.AVAILABLE);
    }

    //helpers//
    private void givenStaffAndUser(User user) {
        when(userRepository.findById(3L)).thenReturn(Optional.of(staff));
        when(userRepository.findById(user.getUserId())).thenReturn(Optional.of(user));
    }

    private void givenSavesReturnArgument() {
        when(checkoutRepository.save(any(Checkout.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    // checkout//
    @Test
    void checkout_availableEquipment_recordsCheckoutDateAndStudentDueDate() {
        givenStaffAndUser(student);
        when(equipmentRepository.findById(101L)).thenReturn(Optional.of(laptop));
        givenSavesReturnArgument();

        Checkout result = service.checkoutEquipment(3L, 1L, 101L);

        assertEquals(TODAY, result.getCheckoutDate());
        assertEquals(TODAY.plusDays(7), result.getDueDate());
        assertTrue(result.isActive());
        assertEquals(EquipmentStatus.CHECKED_OUT, laptop.getStatus());
    }

    @Test
    void checkout_faculty_getsLongerLoanPeriod() {
        givenStaffAndUser(faculty);
        when(equipmentRepository.findById(101L)).thenReturn(Optional.of(laptop));
        givenSavesReturnArgument();

        Checkout result = service.checkoutEquipment(3L, 2L, 101L);

        assertEquals(TODAY.plusDays(14), result.getDueDate());
    }

    @Test
    void checkout_success_savesEquipmentAndCheckoutThenNotifies() {
        givenStaffAndUser(student);
        when(equipmentRepository.findById(101L)).thenReturn(Optional.of(laptop));
        givenSavesReturnArgument();

        Checkout result = service.checkoutEquipment(3L, 1L, 101L);

        InOrder order = inOrder(equipmentRepository, checkoutRepository, notificationService);
        order.verify(equipmentRepository).save(laptop);
        order.verify(checkoutRepository).save(result);
        order.verify(notificationService).notifyCheckoutCompleted(student, result);
    }

    @Test
    void checkout_reservedByTheSameUser_fulfillsReservation() {
        laptop.setStatus(EquipmentStatus.RESERVED);
        Reservation reservation = new Reservation(student, laptop, TODAY);
        givenStaffAndUser(student);
        when(equipmentRepository.findById(101L)).thenReturn(Optional.of(laptop));
        when(reservationRepository.findActiveByEquipmentId(101L)).thenReturn(Optional.of(reservation));
        when(reservationRepository.findActiveByUserId(1L)).thenReturn(List.of(reservation));
        givenSavesReturnArgument();

        service.checkoutEquipment(3L, 1L, 101L);

        assertEquals(ReservationStatus.FULFILLED, reservation.getStatus());
        assertEquals(EquipmentStatus.CHECKED_OUT, laptop.getStatus());
        verify(reservationRepository).save(reservation);
    }

    @Test
    void checkout_reservedByAnotherUser_isRejectedWithoutChanges() {
        laptop.setStatus(EquipmentStatus.RESERVED);
        Reservation reservation = new Reservation(faculty, laptop, TODAY);
        givenStaffAndUser(student);
        when(equipmentRepository.findById(101L)).thenReturn(Optional.of(laptop));
        when(reservationRepository.findActiveByEquipmentId(101L)).thenReturn(Optional.of(reservation));

        assertThrows(BusinessRuleException.class, () -> service.checkoutEquipment(3L, 1L, 101L));

        assertEquals(EquipmentStatus.RESERVED, laptop.getStatus());
        verify(checkoutRepository, never()).save(any());
        verify(notificationService, never()).notifyCheckoutCompleted(any(), any());
    }

    @Test
    void checkout_reservedStatusWithoutActiveReservation_isRejected() {
        laptop.setStatus(EquipmentStatus.RESERVED);
        givenStaffAndUser(student);
        when(equipmentRepository.findById(101L)).thenReturn(Optional.of(laptop));
        when(reservationRepository.findActiveByEquipmentId(101L)).thenReturn(Optional.empty());

        assertThrows(BusinessRuleException.class, () -> service.checkoutEquipment(3L, 1L, 101L));

        verify(checkoutRepository, never()).save(any());
    }

    @Test
    void checkout_equipmentInMaintenance_isRejectedAndNothingIsSavedOrSent() {
        laptop.setStatus(EquipmentStatus.MAINTENANCE);
        givenStaffAndUser(student);
        when(equipmentRepository.findById(101L)).thenReturn(Optional.of(laptop));

        assertThrows(BusinessRuleException.class, () -> service.checkoutEquipment(3L, 1L, 101L));

        assertEquals(EquipmentStatus.MAINTENANCE, laptop.getStatus());
        verify(equipmentRepository, never()).save(any());
        verify(checkoutRepository, never()).save(any());
        verify(notificationService, never()).notifyCheckoutCompleted(any(), any());
    }

    @Test
    void checkout_limitReached_isRejected() {
        Checkout c1 = new Checkout(student, laptop, TODAY, TODAY.plusDays(7));
        givenStaffAndUser(student);
        when(equipmentRepository.findById(101L)).thenReturn(Optional.of(laptop));
        when(checkoutRepository.findActiveByUserId(1L)).thenReturn(List.of(c1, c1, c1));

        BusinessRuleException ex
                = assertThrows(BusinessRuleException.class, () -> service.checkoutEquipment(3L, 1L, 101L));

        assertTrue(ex.getMessage().contains("limit"));
        verify(checkoutRepository, never()).save(any());
        verify(notificationService, never()).notifyCheckoutCompleted(any(), any());
    }

    @Test
    void checkout_byNonStaff_isForbidden() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(student));

        assertThrows(UnauthorizedOperationException.class, () -> service.checkoutEquipment(1L, 1L, 101L));

        verifyNoInteractions(checkoutRepository, notificationService);
    }

    @Test
    void checkout_unknownEquipment_throwsNotFound() {
        givenStaffAndUser(student);
        when(equipmentRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.checkoutEquipment(3L, 1L, 999L));
    }

    @Test
    void checkout_unknownUser_throwsNotFound() {
        when(userRepository.findById(3L)).thenReturn(Optional.of(staff));
        when(userRepository.findById(77L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.checkoutEquipment(3L, 77L, 101L));
    }

    //return//
    @Test
    void return_activeCheckout_recordsReturnDateAndMakesEquipmentAvailable() {
        laptop.setStatus(EquipmentStatus.CHECKED_OUT);
        Checkout checkout = new Checkout(student, laptop, TODAY.minusDays(3), TODAY.plusDays(4));
        when(userRepository.findById(3L)).thenReturn(Optional.of(staff));
        when(checkoutRepository.findById(10L)).thenReturn(Optional.of(checkout));
        when(checkoutRepository.save(checkout)).thenReturn(checkout);

        Checkout result = service.returnEquipment(3L, 10L);

        assertEquals(TODAY, result.getReturnDate());
        assertFalse(result.isActive());
        assertEquals(EquipmentStatus.AVAILABLE, laptop.getStatus());
        verify(equipmentRepository).save(laptop);
        verify(checkoutRepository).save(checkout);
    }

    @Test
    void return_flaggedForMaintenance_setsMaintenanceStatus() {
        laptop.setStatus(EquipmentStatus.CHECKED_OUT);
        Checkout checkout = new Checkout(student, laptop, TODAY.minusDays(3), TODAY.plusDays(4));
        when(userRepository.findById(3L)).thenReturn(Optional.of(staff));
        when(checkoutRepository.findById(10L)).thenReturn(Optional.of(checkout));
        when(checkoutRepository.save(checkout)).thenReturn(checkout);

        service.returnEquipment(3L, 10L, true);

        assertEquals(EquipmentStatus.MAINTENANCE, laptop.getStatus());
    }

    @Test
    void return_alreadyReturned_isRejectedAndStateUnchanged() {
        laptop.setStatus(EquipmentStatus.AVAILABLE);
        Checkout checkout = new Checkout(student, laptop, TODAY.minusDays(3), TODAY.plusDays(4));
        checkout.markReturned(TODAY.minusDays(1));
        when(userRepository.findById(3L)).thenReturn(Optional.of(staff));
        when(checkoutRepository.findById(10L)).thenReturn(Optional.of(checkout));

        assertThrows(BusinessRuleException.class, () -> service.returnEquipment(3L, 10L));

        assertEquals(TODAY.minusDays(1), checkout.getReturnDate());
        verify(equipmentRepository, never()).save(any());
        verify(checkoutRepository, never()).save(any());
    }

    @Test
    void return_unknownCheckout_throwsNotFound() {
        when(userRepository.findById(3L)).thenReturn(Optional.of(staff));
        when(checkoutRepository.findById(404L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.returnEquipment(3L, 404L));
    }

    @Test
    void return_byFaculty_isForbidden() {
        when(userRepository.findById(2L)).thenReturn(Optional.of(faculty));

        assertThrows(UnauthorizedOperationException.class, () -> service.returnEquipment(2L, 10L));

        verifyNoInteractions(checkoutRepository, equipmentRepository);
    }

    // queries//
    @Test
    void getUserCheckouts_delegatesToRepository() {
        Checkout checkout = new Checkout(student, laptop, TODAY, TODAY.plusDays(7));
        when(checkoutRepository.findActiveByUserId(1L)).thenReturn(List.of(checkout));

        List<Checkout> result = service.getUserCheckouts(1L);

        assertEquals(1, result.size());
        assertEquals(TODAY.plusDays(7), result.get(0).getDueDate());
    }

    @Test
    void getCheckout_existing_returnsIt() {
        Checkout checkout = new Checkout(student, laptop, TODAY, TODAY.plusDays(7));
        when(checkoutRepository.findById(10L)).thenReturn(Optional.of(checkout));

        assertSame(checkout, service.getCheckout(10L));
    }
}
