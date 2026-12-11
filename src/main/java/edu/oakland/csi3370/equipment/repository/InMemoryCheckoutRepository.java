package edu.oakland.csi3370.equipment.repository;

import edu.oakland.csi3370.equipment.domain.Checkout;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Keeps checkouts in memory while the application runs and gives each new
 * checkout the next id (1, 2, 3, ...).
 */
public class InMemoryCheckoutRepository implements ICheckoutRepository {

    private final Map<Long, Checkout> checkoutsById = new LinkedHashMap<>();
    private long nextId = 1;

    @Override
    public Optional<Checkout> findById(Long id) {
        return Optional.ofNullable(checkoutsById.get(id));
    }

    @Override
    public List<Checkout> findActiveByUserId(Long userId) {
        return checkoutsById.values().stream()
                .filter(Checkout::isActive)
                .filter(c -> c.getUser().getUserId().equals(userId))
                .toList();
    }

    @Override
    public Checkout save(Checkout checkout) {
        if (checkout.getCheckoutId() == null) {
            GeneratedIds.assign(checkout, "checkoutId", nextId++);
        }
        checkoutsById.put(checkout.getCheckoutId(), checkout);
        return checkout;
    }
}
