package edu.oakland.csi3370.equipment.repository;

import edu.oakland.csi3370.equipment.domain.User;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Keeps users in memory while the application runs.
 */
public class InMemoryUserRepository implements IUserRepository {

    private final Map<Long, User> usersById = new LinkedHashMap<>();

    @Override
    public Optional<User> findById(Long id) {
        return Optional.ofNullable(usersById.get(id));
    }

    public User add(User user) {
        usersById.put(user.getUserId(), user);
        return user;
    }

    public List<User> findAll() {
        return new ArrayList<>(usersById.values());
    }
}
