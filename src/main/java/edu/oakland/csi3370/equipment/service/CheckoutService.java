package edu.oakland.csi3370.equipment.service;

import edu.oakland.csi3370.equipment.domain.Checkout;
import edu.oakland.csi3370.equipment.domain.Equipment;
import edu.oakland.csi3370.equipment.domain.EquipmentStatus;
import edu.oakland.csi3370.equipment.domain.Reservation;
import edu.oakland.csi3370.equipment.domain.Role;
import edu.oakland.csi3370.equipment.domain.User;
import edu.oakland.csi3370.equipment.exception.BusinessRuleException;
import edu.oakland.csi3370.equipment.exception.ResourceNotFoundException;
import edu.oakland.csi3370.equipment.exception.UnauthorizedOperationException;
import edu.oakland.csi3370.equipment.notification.INotificationService;
import edu.oakland.csi3370.equipment.repository.ICheckoutRepository;
import edu.oakland.csi3370.equipment.repository.IEquipmentRepository;
import edu.oakland.csi3370.equipment.repository.IReservationRepository;
import edu.oakland.csi3370.equipment.repository.IUserRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CheckoutService {

    private final ICheckoutRepository checkoutRepository;
    private final IEquipmentRepository equipmentRepository;
    private final IReservationRepository reservationRepository;
    private final IUserRepository userRepository;
    private final INotificationService notificationService;
    private final ReservationLimitPolicy limitPolicy;
    private final Clock clock;

    public CheckoutService(ICheckoutRepository checkoutRepository,
            IEquipmentRepository equipmentRepository,
            IReservationRepository reservationRepository,
            IUserRepository userRepository,
            INotificationService notificationService,
            ReservationLimitPolicy limitPolicy,
            Clock clock) {
        this.checkoutRepository = checkoutRepository;
        this.equipmentRepository = equipmentRepository;
        this.reservationRepository = reservationRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
        this.limitPolicy = limitPolicy;
        this.clock = clock;
    }

    @Transactional
    public Checkout checkoutEquipment(Long staffId, Long userId, Long equipmentId) {
        requireStaff(staffId);
        User user = findUser(userId);
        Equipment equipment = findEquipment(equipmentId);

        Optional<Reservation> reservationToFulfill = Optional.empty();
        if (equipment.getStatus() == EquipmentStatus.RESERVED) {
            Reservation reservation = reservationRepository.findActiveByEquipmentId(equipmentId)
                    .orElseThrow(() -> new BusinessRuleException(
                            "Equipment " + equipmentId + " is RESERVED but has no active reservation"));
            if (!reservation.getUser().getUserId().equals(userId)) {
                throw new BusinessRuleException(
                        "Equipment " + equipmentId + " is reserved by another user");
            }
            reservationToFulfill = Optional.of(reservation);
        } else if (!equipment.isAvailable()) {
            throw new BusinessRuleException("Equipment " + equipmentId
                    + " is not available for checkout (status: " + equipment.getStatus() + ")");
        }

        int used = checkoutRepository.findActiveByUserId(userId).size()
                + reservationRepository.findActiveByUserId(userId).size()
                - (reservationToFulfill.isPresent() ? 1 : 0);
        if (limitPolicy.hasReachedLimit(user.getRole(), used)) {
            throw new BusinessRuleException("Reservation/checkout limit of "
                    + limitPolicy.getMaxActive(user.getRole()) + " reached for role " + user.getRole());
        }

        LocalDate checkoutDate = LocalDate.now(clock);
        LocalDate dueDate = checkoutDate.plusDays(limitPolicy.getLoanDays(user.getRole()));

        reservationToFulfill.ifPresent(reservation -> {
            reservation.fulfill();
            reservationRepository.save(reservation);
        });
        equipment.setStatus(EquipmentStatus.CHECKED_OUT);
        equipmentRepository.save(equipment);
        Checkout saved = checkoutRepository.save(new Checkout(user, equipment, checkoutDate, dueDate));

        notificationService.notifyCheckoutCompleted(user, saved);
        return saved;
    }

    public Checkout returnEquipment(Long staffId, Long checkoutId) {
        return returnEquipment(staffId, checkoutId, false);
    }

    @Transactional
    public Checkout returnEquipment(Long staffId, Long checkoutId, boolean needsMaintenance) {
        requireStaff(staffId);
        Checkout checkout = getCheckout(checkoutId);
        checkout.markReturned(LocalDate.now(clock));

        Equipment equipment = checkout.getEquipment();
        equipment.setStatus(needsMaintenance ? EquipmentStatus.MAINTENANCE : EquipmentStatus.AVAILABLE);
        equipmentRepository.save(equipment);
        return checkoutRepository.save(checkout);
    }

    @Transactional(readOnly = true)
    public Checkout getCheckout(Long id) {
        return checkoutRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Checkout " + id + " not found"));
    }

    @Transactional(readOnly = true)
    public List<Checkout> getUserCheckouts(Long userId) {
        return checkoutRepository.findActiveByUserId(userId);
    }

    private void requireStaff(Long staffId) {
        User staff = findUser(staffId);
        if (staff.getRole() != Role.STAFF) {
            throw new UnauthorizedOperationException("Only staff/administrators may perform this operation");
        }
    }

    private User findUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User " + id + " not found"));
    }

    private Equipment findEquipment(Long id) {
        return equipmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Equipment " + id + " not found"));
    }
}
