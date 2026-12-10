package edu.oakland.csi3370.equipment.repository;

import edu.oakland.csi3370.equipment.domain.Checkout;
import java.util.List;
import java.util.Optional;

public interface ICheckoutRepository {

    Optional<Checkout> findById(Long id);

    List<Checkout> findActiveByUserId(Long userId);

    Checkout save(Checkout checkout);
}
