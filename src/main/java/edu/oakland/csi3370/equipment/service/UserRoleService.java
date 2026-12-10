package edu.oakland.csi3370.equipment.service;

import java.util.NoSuchElementException;
import java.util.Objects;

import org.springframework.stereotype.Service;

import edu.oakland.csi3370.equipment.domain.Role;
import edu.oakland.csi3370.equipment.domain.User;
import edu.oakland.csi3370.equipment.repository.IUserRepository;

@Service
public class UserRoleService {

    private final IUserRepository userRepository;

    public UserRoleService(IUserRepository userRepository) {
        this.userRepository = Objects.requireNonNull(userRepository);
    }

    public Role getUserRole(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NoSuchElementException("User not found: " + userId));
        return user.getRole();
    }

    public boolean hasRole(Long userId, Role expectedRole) {
        Objects.requireNonNull(expectedRole);
        return getUserRole(userId) == expectedRole;
    }
}
