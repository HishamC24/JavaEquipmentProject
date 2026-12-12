package edu.oakland.csi3370.equipment.repository;

import edu.oakland.csi3370.equipment.domain.Reservation;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

//Keeps reservations in memory while the application runs and gives each new reservation the next id 
public class InMemoryReservationRepository implements IReservationRepository {

    private final Map<Long, Reservation> reservationsById = new LinkedHashMap<>();
    private long nextId = 1;

    @Override
    public Optional<Reservation> findById(Long id) {
        return Optional.ofNullable(reservationsById.get(id));
    }

    @Override
    public Optional<Reservation> findActiveByEquipmentId(Long equipmentId) {
        return reservationsById.values().stream()
                .filter(Reservation::isActive)
                .filter(r -> r.getEquipment().getEquipmentId().equals(equipmentId))
                .findFirst();
    }

    @Override
    public List<Reservation> findActiveByUserId(Long userId) {
        return reservationsById.values().stream()
                .filter(Reservation::isActive)
                .filter(r -> r.getUser().getUserId().equals(userId))
                .toList();
    }

    @Override
    public Reservation save(Reservation reservation) {
        if (reservation.getReservationId() == null) {
            GeneratedIds.assign(reservation, "reservationId", nextId++);
        }
        reservationsById.put(reservation.getReservationId(), reservation);
        return reservation;
    }

@Override
public Optional<Reservation> findById(Long reservationId) {
    return Optional.ofNullable(
            reservationsById.get(reservationId));
}

}
