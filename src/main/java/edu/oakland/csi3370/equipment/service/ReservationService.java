package edu.oakland.csi3370.equipment.service;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
import edu.oakland.csi3370.equipment.exception.UnauthorizedOperationException;
/**
 * FR-8 Create Reservation, plus looking up and cancelling reservations (used by the REST API).
 */
@Service
public class ReservationService {

    private final IReservationRepository reservationRepository;
    private final IEquipmentRepository equipmentRepository;
    private final IUserRepository userRepository;
    private final ICheckoutRepository checkoutRepository;
    private final INotificationService notificationService;
    private final ReservationLimitPolicy limitPolicy;
    private final Clock clock;

    public ReservationService(IReservationRepository reservationRepository,
            IEquipmentRepository equipmentRepository,
            IUserRepository userRepository,
            ICheckoutRepository checkoutRepository,
            INotificationService notificationService,
            ReservationLimitPolicy limitPolicy,
            Clock clock) {
        this.reservationRepository = reservationRepository;
        this.equipmentRepository = equipmentRepository;
        this.userRepository = userRepository;
        this.checkoutRepository = checkoutRepository;
        this.notificationService = notificationService;
        this.limitPolicy = limitPolicy;
        this.clock = clock;
    }

    @Transactional
    public Reservation createReservation(Long userId, Long equipmentId) {
        User user = findUser(userId);
        Equipment equipment = equipmentRepository.findById(equipmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Equipment " + equipmentId + " not found"));

        // Only AVAILABLE equipment with no open reservation can be reserved.
        if (!equipment.isAvailable()) {
            throw new BusinessRuleException("Equipment " + equipmentId
                    + " is not available for reservation (status: " + equipment.getStatus() + ")");
        }
        if (reservationRepository.findActiveByEquipmentId(equipmentId).isPresent()) {
            throw new BusinessRuleException("Equipment " + equipmentId + " already has an active reservation");
        }

        // Eligible user = below the role's limit (same count CheckoutService uses).
        int used = checkoutRepository.findActiveByUserId(userId).size()
                + reservationRepository.findActiveByUserId(userId).size();
        if (limitPolicy.hasReachedLimit(user.getRole(), used)) {
            throw new BusinessRuleException("Reservation/checkout limit of "
                    + limitPolicy.getMaxActive(user.getRole()) + " reached for role " + user.getRole());
        }

        equipment.setStatus(EquipmentStatus.RESERVED);
        equipmentRepository.save(equipment);
        Reservation saved = reservationRepository.save(
                new Reservation(user, equipment, LocalDate.now(clock)));

        notificationService.notifyReservationCreated(user, saved);
        return saved;
    }

    /**
     * Active reservations for one user (shown on the UI's My Items tab).
     */
    @Transactional(readOnly = true)
    public List<Reservation> getUserReservations(Long userId) {
        return reservationRepository.findActiveByUserId(userId);
    }

    @Transactional(readOnly = true)
    public Reservation getReservation(Long reservationId) {
        return reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation " + reservationId + " not found"));
    }

    // cancels active reservation
    @Transactional
    public Reservation cancelReservation(Long userId, Long reservationId) {
        User user = findUser(userId);
        Reservation reservation = getReservation(reservationId);

        boolean isOwner = reservation.getUser().getUserId().equals(userId);
        if (!isOwner && user.getRole() != Role.STAFF) {
            throw new UnauthorizedOperationException("Only the user who made reservation " + reservationId
                    + " or staff may cancel it");
        }

        reservation.cancel(); // throws BusinessRuleException if it is not active
        Equipment equipment = reservation.getEquipment();
        if (equipment.getStatus() == EquipmentStatus.RESERVED) {
            equipment.setStatus(EquipmentStatus.AVAILABLE);
            equipmentRepository.save(equipment);
        }
        return reservationRepository.save(reservation);
    }

    private User findUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User " + userId + " not found"));
    }
}
