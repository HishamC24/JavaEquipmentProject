package edu.oakland.csi3370.equipment.domain;

import edu.oakland.csi3370.equipment.exception.BusinessRuleException;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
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

    protected Checkout() {
    }

    public Checkout(User user, Equipment equipment, LocalDate checkoutDate, LocalDate dueDate) {
        if (dueDate.isBefore(checkoutDate)) {
            throw new BusinessRuleException("Due date cannot be earlier than the checkout date");
        }
        this.user = user;
        this.equipment = equipment;
        this.checkoutDate = checkoutDate;
        this.dueDate = dueDate;
    }

    public Long getCheckoutId() {
        return checkoutId;
    }

    public User getUser() {
        return user;
    }

    public Equipment getEquipment() {
        return equipment;
    }

    public LocalDate getCheckoutDate() {
        return checkoutDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public boolean isActive() {
        return returnDate == null;
    }

    public boolean isOverdue(LocalDate today) {
        return isActive() && today.isAfter(dueDate);
    }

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
