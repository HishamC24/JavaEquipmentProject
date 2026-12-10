package edu.oakland.csi3370.equipment.dto;

import edu.oakland.csi3370.equipment.domain.Checkout;
import java.time.LocalDate;

public record CheckoutResponse(
        Long checkoutId,
        Long userId,
        Long equipmentId,
        String equipmentName,
        LocalDate checkoutDate,
        LocalDate dueDate,
        LocalDate returnDate,
        boolean active) {

    public static CheckoutResponse from(Checkout c) {
        return new CheckoutResponse(
                c.getCheckoutId(),
                c.getUser().getUserId(),
                c.getEquipment().getEquipmentId(),
                c.getEquipment().getName(),
                c.getCheckoutDate(),
                c.getDueDate(),
                c.getReturnDate(),
                c.isActive());
    }
}
