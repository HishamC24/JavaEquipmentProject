package edu.oakland.csi3370.equipment.repository;

import edu.oakland.csi3370.equipment.domain.Checkout;
import edu.oakland.csi3370.equipment.jpa.SpringDataCheckoutRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class DatabaseCheckoutRepository implements ICheckoutRepository {

    private final SpringDataCheckoutRepository jpa;

    public DatabaseCheckoutRepository(SpringDataCheckoutRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Optional<Checkout> findById(Long id) {
        return jpa.findById(id);
    }

    @Override
    public List<Checkout> findActiveByUserId(Long userId) {
        return jpa.findByUserUserIdAndReturnDateIsNull(userId);
    }

    @Override
    public Checkout save(Checkout checkout) {
        return jpa.save(checkout);
    }
}
