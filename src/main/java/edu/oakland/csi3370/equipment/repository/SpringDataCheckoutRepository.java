package edu.oakland.csi3370.equipment.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import edu.oakland.csi3370.equipment.domain.Checkout;

public interface SpringDataCheckoutRepository extends JpaRepository<Checkout, Long> {

    List<Checkout> findByUserUserIdAndReturnDateIsNull(Long userId);
}
