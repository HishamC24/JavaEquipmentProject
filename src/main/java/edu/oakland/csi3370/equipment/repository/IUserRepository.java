package edu.oakland.csi3370.equipment.repository;

import java.util.Optional;

import edu.oakland.csi3370.equipment.domain.User;

public interface IUserRepository {

    Optional<User> findById(Long id);
}
