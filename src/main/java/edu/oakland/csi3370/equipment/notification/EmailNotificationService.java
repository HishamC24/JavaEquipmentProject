package edu.oakland.csi3370.equipment.notification;

import edu.oakland.csi3370.equipment.domain.Checkout;
import edu.oakland.csi3370.equipment.domain.Reservation;
import edu.oakland.csi3370.equipment.domain.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class EmailNotificationService implements INotificationService {

    private static final Logger log = LoggerFactory.getLogger(EmailNotificationService.class);

    @Override
    public void notifyReservationCreated(User user, Reservation reservation) {
        log.info("EMAIL to {}: {}", user.getEmail(), reservationMessage(user, reservation));
    }

    @Override
    public void notifyCheckoutCompleted(User user, Checkout checkout) {
        log.info("EMAIL to {}: {}", user.getEmail(), checkoutMessage(user, checkout));
    }

    String reservationMessage(User user, Reservation reservation) {
        return "Hello " + user.getName() + ", your reservation number is " + reservation.getReservationId()
                + " for " + reservation.getEquipment().getName() + " was created successfully.";
    }

    String checkoutMessage(User user, Checkout checkout) {
        return "Hello " + user.getName() + ", " + checkout.getEquipment().getName()
                + " has been checked out to you. It's due on " + checkout.getDueDate() + ".";
    }
}
