package edu.oakland.csi3370.equipment.domain;

import java.time.LocalDate;

import edu.oakland.csi3370.equipment.exception.BusinessRuleException;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "reservations")
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long reservationId;

    @ManyToOne(optional = false)
    private User user;

    @ManyToOne(optional = false)
    private Equipment equipment;

    private LocalDate reservationDate;

    @Enumerated(EnumType.STRING)
    private ReservationStatus status;

    protected Reservation() {
    }

    public Reservation(User user, Equipment equipment, LocalDate reservationDate) {
        this.user = user;
        this.equipment = equipment;
        this.reservationDate = reservationDate;
        this.status = ReservationStatus.ACTIVE;
    }

    public Long getReservationId() {
        return reservationId;
    }

    public User getUser() {
        return user;
    }

    public Equipment getEquipment() {
        return equipment;
    }

    public LocalDate getReservationDate() {
        return reservationDate;
    }

    public ReservationStatus getStatus() {
        return status;
    }

    public boolean isActive() {
        return status == ReservationStatus.ACTIVE;
    }

    public void fulfill() {
        if (!isActive()) {
            throw new BusinessRuleException("Reservation " + reservationId + " is not active");
        }
        this.status = ReservationStatus.FULFILLED;
    }

    public void cancel() {
        if (!isActive()) {
            throw new BusinessRuleException("Reservation " + reservationId + " is not active");
        }
        this.status = ReservationStatus.CANCELLED;
    }
}
