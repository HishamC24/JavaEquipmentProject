package edu.oakland.csi3370.equipment.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import edu.oakland.csi3370.equipment.domain.Equipment;
import edu.oakland.csi3370.equipment.domain.EquipmentStatus;
import edu.oakland.csi3370.equipment.domain.StaffMember;
import edu.oakland.csi3370.equipment.domain.Student;
import edu.oakland.csi3370.equipment.dto.EquipmentAvailability;
import edu.oakland.csi3370.equipment.exception.BusinessRuleException;
import edu.oakland.csi3370.equipment.exception.ResourceNotFoundException;
import edu.oakland.csi3370.equipment.exception.UnauthorizedOperationException;
import edu.oakland.csi3370.equipment.repository.IEquipmentRepository;
import edu.oakland.csi3370.equipment.repository.IUserRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EquipmentServiceTest {

    private static final Long STAFF_ID = 1L;
    private static final Long STUDENT_ID = 2L;

    @Mock
    private IEquipmentRepository equipmentRepository;

    @Mock
    private IUserRepository userRepository;

    private EquipmentService equipmentService;

    @BeforeEach
    void setUp() {
        equipmentService = new EquipmentService(equipmentRepository, userRepository);
    }

    private void givenStaff() {
        when(userRepository.findById(STAFF_ID))
                .thenReturn(Optional.of(new StaffMember(STAFF_ID, "Sam Staff", "sam@oakland.edu")));
    }


    @Test
    void addEquipment_staffAddsNewEquipment_savesAsAvailable() {
        // Arrange
        givenStaff();
        when(equipmentRepository.existsById(101L)).thenReturn(false);
        when(equipmentRepository.save(any(Equipment.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        Equipment result = equipmentService.addEquipment(STAFF_ID, 101L, " Dell Laptop ", "Laptop", null);

        // Assert
        assertEquals(101L, result.getEquipmentId());
        assertEquals("Dell Laptop", result.getName());
        assertEquals("Laptop", result.getType());
        assertEquals(EquipmentStatus.AVAILABLE, result.getStatus());
        verify(equipmentRepository).save(any(Equipment.class));
    }

    @Test
    void addEquipment_canStartInMaintenance() {
        givenStaff();
        when(equipmentRepository.existsById(102L)).thenReturn(false);
        when(equipmentRepository.save(any(Equipment.class))).thenAnswer(inv -> inv.getArgument(0));

        Equipment result = equipmentService.addEquipment(STAFF_ID, 102L, "Projector", "AV",
                EquipmentStatus.MAINTENANCE);

        assertEquals(EquipmentStatus.MAINTENANCE, result.getStatus());
    }

    @Test
    void addEquipment_nonStaffUser_isRejected() {
        when(userRepository.findById(STUDENT_ID))
                .thenReturn(Optional.of(new Student(STUDENT_ID, "Stu Dent", "stu@oakland.edu")));

        assertThrows(UnauthorizedOperationException.class,
                () -> equipmentService.addEquipment(STUDENT_ID, 101L, "Laptop", "Laptop", null));
        verify(equipmentRepository, never()).save(any());
    }

    @Test
    void addEquipment_unknownStaffId_throwsNotFound() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> equipmentService.addEquipment(99L, 101L, "Laptop", "Laptop", null));
    }

    @Test
    void addEquipment_duplicateId_isRejected() {
        givenStaff();
        when(equipmentRepository.existsById(101L)).thenReturn(true);

        assertThrows(BusinessRuleException.class,
                () -> equipmentService.addEquipment(STAFF_ID, 101L, "Laptop", "Laptop", null));
        verify(equipmentRepository, never()).save(any());
    }

    @Test
    void addEquipment_missingId_isRejected() {
        givenStaff();

        assertThrows(BusinessRuleException.class,
                () -> equipmentService.addEquipment(STAFF_ID, null, "Laptop", "Laptop", null));
    }

    @Test
    void addEquipment_blankName_isRejected() {
        givenStaff();
        when(equipmentRepository.existsById(101L)).thenReturn(false);

        assertThrows(BusinessRuleException.class,
                () -> equipmentService.addEquipment(STAFF_ID, 101L, "  ", "Laptop", null));
        verify(equipmentRepository, never()).save(any());
    }

    @Test
    void addEquipment_missingType_isRejected() {
        givenStaff();
        when(equipmentRepository.existsById(101L)).thenReturn(false);

        assertThrows(BusinessRuleException.class,
                () -> equipmentService.addEquipment(STAFF_ID, 101L, "Laptop", null, null));
    }

    @Test
    void addEquipment_asCheckedOut_isRejected() {
        givenStaff();
        when(equipmentRepository.existsById(101L)).thenReturn(false);

        assertThrows(BusinessRuleException.class,
                () -> equipmentService.addEquipment(STAFF_ID, 101L, "Laptop", "Laptop",
                        EquipmentStatus.CHECKED_OUT));
        verify(equipmentRepository, never()).save(any());
    }



    @Test
    void updateEquipment_changesNameTypeAndStatus() {
        givenStaff();
        Equipment equipment = new Equipment(101L, "Old", "Laptop", EquipmentStatus.AVAILABLE);
        when(equipmentRepository.findById(101L)).thenReturn(Optional.of(equipment));
        when(equipmentRepository.save(equipment)).thenReturn(equipment);

        Equipment result = equipmentService.updateEquipment(STAFF_ID, 101L, "New", "Tablet",
                EquipmentStatus.MAINTENANCE);

        assertEquals("New", result.getName());
        assertEquals("Tablet", result.getType());
        assertEquals(EquipmentStatus.MAINTENANCE, result.getStatus());
        verify(equipmentRepository).save(equipment);
    }

    @Test
    void updateEquipment_nullFieldsAreLeftUnchanged() {
        givenStaff();
        Equipment equipment = new Equipment(101L, "Laptop", "Laptop", EquipmentStatus.MAINTENANCE);
        when(equipmentRepository.findById(101L)).thenReturn(Optional.of(equipment));
        when(equipmentRepository.save(equipment)).thenReturn(equipment);

        Equipment result = equipmentService.updateEquipment(STAFF_ID, 101L, null, null,
                EquipmentStatus.AVAILABLE);

        assertEquals("Laptop", result.getName());
        assertEquals("Laptop", result.getType());
        assertEquals(EquipmentStatus.AVAILABLE, result.getStatus());
    }

    @Test
    void updateEquipment_renameWhileCheckedOut_isAllowed() {
        givenStaff();
        Equipment equipment = new Equipment(101L, "Laptop", "Laptop", EquipmentStatus.CHECKED_OUT);
        when(equipmentRepository.findById(101L)).thenReturn(Optional.of(equipment));
        when(equipmentRepository.save(equipment)).thenReturn(equipment);

        Equipment result = equipmentService.updateEquipment(STAFF_ID, 101L, "Laptop #1", null,
                EquipmentStatus.CHECKED_OUT);

        assertEquals("Laptop #1", result.getName());
        assertEquals(EquipmentStatus.CHECKED_OUT, result.getStatus());
    }

    @Test
    void updateEquipment_statusChangeWhileCheckedOut_isRejected() {
        givenStaff();
        Equipment equipment = new Equipment(101L, "Laptop", "Laptop", EquipmentStatus.CHECKED_OUT);
        when(equipmentRepository.findById(101L)).thenReturn(Optional.of(equipment));

        assertThrows(BusinessRuleException.class,
                () -> equipmentService.updateEquipment(STAFF_ID, 101L, null, null, EquipmentStatus.AVAILABLE));
        assertEquals(EquipmentStatus.CHECKED_OUT, equipment.getStatus());
        verify(equipmentRepository, never()).save(any());
    }

    @Test
    void updateEquipment_settingReservedDirectly_isRejected() {
        givenStaff();
        Equipment equipment = new Equipment(101L, "Laptop", "Laptop", EquipmentStatus.AVAILABLE);
        when(equipmentRepository.findById(101L)).thenReturn(Optional.of(equipment));

        assertThrows(BusinessRuleException.class,
                () -> equipmentService.updateEquipment(STAFF_ID, 101L, null, null, EquipmentStatus.RESERVED));
        verify(equipmentRepository, never()).save(any());
    }

    @Test
    void updateEquipment_blankName_isRejected() {
        givenStaff();
        Equipment equipment = new Equipment(101L, "Laptop", "Laptop", EquipmentStatus.AVAILABLE);
        when(equipmentRepository.findById(101L)).thenReturn(Optional.of(equipment));

        assertThrows(BusinessRuleException.class,
                () -> equipmentService.updateEquipment(STAFF_ID, 101L, "", null, null));
    }

    @Test
    void updateEquipment_unknownEquipment_throwsNotFound() {
        givenStaff();
        when(equipmentRepository.findById(404L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> equipmentService.updateEquipment(STAFF_ID, 404L, "X", null, null));
    }

    @Test
    void updateEquipment_nonStaffUser_isRejected() {
        when(userRepository.findById(STUDENT_ID))
                .thenReturn(Optional.of(new Student(STUDENT_ID, "Stu Dent", "stu@oakland.edu")));

        assertThrows(UnauthorizedOperationException.class,
                () -> equipmentService.updateEquipment(STUDENT_ID, 101L, "X", null, null));
        verify(equipmentRepository, never()).findById(any());
    }


    @Test
    void searchEquipment_byType_usesTypeQuery() {
        Equipment laptop = new Equipment(101L, "Dell", "Laptop", EquipmentStatus.AVAILABLE);
        when(equipmentRepository.findByType("Laptop")).thenReturn(List.of(laptop));

        List<Equipment> results = equipmentService.searchEquipment(" Laptop ", false);

        assertEquals(List.of(laptop), results);
        verify(equipmentRepository).findByType("Laptop");
        verify(equipmentRepository, never()).findAll();
    }

    @Test
    void searchEquipment_noType_returnsAll() {
        Equipment laptop = new Equipment(101L, "Dell", "Laptop", EquipmentStatus.AVAILABLE);
        Equipment camera = new Equipment(102L, "Canon", "Camera", EquipmentStatus.CHECKED_OUT);
        when(equipmentRepository.findAll()).thenReturn(List.of(laptop, camera));

        List<Equipment> results = equipmentService.searchEquipment(null, false);

        assertEquals(2, results.size());
        verify(equipmentRepository).findAll();
    }

    @Test
    void searchEquipment_availableOnly_filtersOutUnavailable() {
        Equipment available = new Equipment(101L, "Dell", "Laptop", EquipmentStatus.AVAILABLE);
        Equipment reserved = new Equipment(102L, "HP", "Laptop", EquipmentStatus.RESERVED);
        Equipment repair = new Equipment(103L, "Lenovo", "Laptop", EquipmentStatus.MAINTENANCE);
        when(equipmentRepository.findByType("Laptop")).thenReturn(List.of(available, reserved, repair));

        List<Equipment> results = equipmentService.searchEquipment("Laptop", true);

        assertEquals(List.of(available), results);
    }

    @Test
    void searchEquipment_blankType_returnsAll() {
        when(equipmentRepository.findAll()).thenReturn(List.of());

        List<Equipment> results = equipmentService.searchEquipment("   ", true);

        assertTrue(results.isEmpty());
        verify(equipmentRepository).findAll();
    }


    @Test
    void getAvailability_availableEquipment_isReservableAndCheckoutable() {
        Equipment equipment = new Equipment(101L, "Dell", "Laptop", EquipmentStatus.AVAILABLE);
        when(equipmentRepository.findById(101L)).thenReturn(Optional.of(equipment));

        EquipmentAvailability availability = equipmentService.getAvailability(101L);

        assertTrue(availability.availableForReservation());
        assertTrue(availability.availableForCheckout());
        assertEquals(EquipmentStatus.AVAILABLE, availability.status());
        assertEquals("Dell", availability.name());
    }

    @Test
    void getAvailability_reservedEquipment_isNotAvailable() {
        when(equipmentRepository.findById(101L))
                .thenReturn(Optional.of(new Equipment(101L, "Dell", "Laptop", EquipmentStatus.RESERVED)));

        EquipmentAvailability availability = equipmentService.getAvailability(101L);

        assertFalse(availability.availableForReservation());
        assertFalse(availability.availableForCheckout());
    }

    @Test
    void getAvailability_checkedOutEquipment_isNotAvailable() {
        when(equipmentRepository.findById(101L))
                .thenReturn(Optional.of(new Equipment(101L, "Dell", "Laptop", EquipmentStatus.CHECKED_OUT)));

        assertFalse(equipmentService.getAvailability(101L).availableForReservation());
    }

    @Test
    void getAvailability_maintenanceEquipment_isNotAvailable() {
        when(equipmentRepository.findById(101L))
                .thenReturn(Optional.of(new Equipment(101L, "Dell", "Laptop", EquipmentStatus.MAINTENANCE)));

        EquipmentAvailability availability = equipmentService.getAvailability(101L);

        assertFalse(availability.availableForReservation());
        assertEquals("Under maintenance", availability.message());
    }

    @Test
    void getAvailability_unknownEquipment_throwsNotFound() {
        when(equipmentRepository.findById(404L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> equipmentService.getAvailability(404L));
    }
}
