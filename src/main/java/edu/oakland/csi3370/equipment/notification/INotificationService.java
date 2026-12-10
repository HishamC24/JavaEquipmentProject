package edu.oakland.csi3370.equipment.notification;

import edu.oakland.csi3370.equipment.domain.Checkout;
import edu.oakland.csi3370.equipment.domain.Reservation;
import edu.oakland.csi3370.equipment.domain.User;

public interface INotificationService {

    void notifyReservationCreated(User user, Reservation reservation);

    void notifyCheckoutCompleted(User user, Checkout checkout);
}
