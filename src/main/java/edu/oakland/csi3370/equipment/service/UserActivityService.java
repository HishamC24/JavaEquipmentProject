package edu.oakland.csi3370.equipment.service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;

import org.springframework.stereotype.Service;

import edu.oakland.csi3370.equipment.domain.Checkout;
import edu.oakland.csi3370.equipment.domain.Reservation;
import edu.oakland.csi3370.equipment.domain.User;
import edu.oakland.csi3370.equipment.domain.UserActivity;
import edu.oakland.csi3370.equipment.repository.ICheckoutRepository;
import edu.oakland.csi3370.equipment.repository.IReservationRepository;
import edu.oakland.csi3370.equipment.repository.IUserRepository;

@Service
public class UserActivityService {

    private final IUserRepository userRepository;
    private final IReservationRepository reservationRepository;
    private final ICheckoutRepository checkoutRepository;

    public UserActivityService(
            IUserRepository userRepository,
            IReservationRepository reservationRepository,
            ICheckoutRepository checkoutRepository) {
        this.userRepository = Objects.requireNonNull(userRepository);
        this.reservationRepository = Objects.requireNonNull(reservationRepository);
        this.checkoutRepository = Objects.requireNonNull(checkoutRepository);
    }

    public UserActivity getUserActivity(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NoSuchElementException("User not found: " + userId));
        List<Long> reservationIds = reservationRepository.findActiveByUserId(userId).stream()
                .map(Reservation::getReservationId)
                .toList();
        List<Long> checkoutIds = checkoutRepository.findActiveByUserId(userId).stream()
                .map(Checkout::getCheckoutId)
                .toList();
        return new UserActivity(user.getUserId(), reservationIds, checkoutIds);
    }
}
