package edu.oakland.csi3370.equipment.repository;

import edu.oakland.csi3370.equipment.domain.User;
import java.util.Optional;

public interface IUserRepository {
    Optional<User> findById(Long id);
}