package com.csi3370.equipment.notification;

import com.csi3370.equipment.domain.Checkout;
import com.csi3370.equipment.domain.Reservation;
import com.csi3370.equipment.domain.User;

public interface INotificationService {
    void notifyReservationCreated(User user, Reservation reservation);
    void notifyCheckoutCompleted(User user, Checkout checkout);
}
