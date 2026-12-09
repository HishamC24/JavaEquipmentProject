package com.csi3370.equipment.domain;

import com.csi3370.equipment.exception.BusinessRuleException;
import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "checkouts")
public class Checkout {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long checkoutId;

    @ManyToOne(optional = false)
    private User user;

    @ManyToOne(optional = false)
    private Equipment equipment;

    private LocalDate checkoutDate;
    private LocalDate dueDate;
    private LocalDate returnDate;

    protected Checkout() { }

    /** checkout date and due date are recorded at creation. */
    public Checkout(User user, Equipment equipment, LocalDate checkoutDate, LocalDate dueDate) {
        if (dueDate.isBefore(checkoutDate)) {
            throw new BusinessRuleException("Due date cannot be earlier than the checkout date");
        }
        this.user = user;
        this.equipment = equipment;
        this.checkoutDate = checkoutDate;
        this.dueDate = dueDate;
    }

    public Long getCheckoutId() { return checkoutId; }
    public User getUser() { return user; }
    public Equipment getEquipment() { return equipment; }
    public LocalDate getCheckoutDate() { return checkoutDate; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDate getReturnDate() { return returnDate; }

    public boolean isActive() {
        return returnDate == null;
    }

    public boolean isOverdue(LocalDate today) {
        return isActive() && today.isAfter(dueDate);
    }

    /** records the return; a checkout can only be returned once. */
    public void markReturned(LocalDate date) {
        if (!isActive()) {
            throw new BusinessRuleException("Checkout " + checkoutId + " has already been returned");
        }
        if (date.isBefore(checkoutDate)) {
            throw new BusinessRuleException("Return date cannot be earlier than the checkout date");
        }
        this.returnDate = date;
    }
}
