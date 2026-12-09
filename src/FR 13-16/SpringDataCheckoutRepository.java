package com.csi3370.equipment.repository.jpa;

import com.csi3370.equipment.domain.Checkout;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataCheckoutRepository extends JpaRepository<Checkout, Long> {
    List<Checkout> findByUserUserIdAndReturnDateIsNull(Long userId);
}
