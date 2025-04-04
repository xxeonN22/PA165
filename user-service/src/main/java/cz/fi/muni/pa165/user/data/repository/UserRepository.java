package cz.fi.muni.pa165.user.data.repository;

import cz.fi.muni.pa165.user.data.model.User;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public class UserRepository {

    private final Map<UUID, User> users = new HashMap<>();

    public Optional<User> findById(UUID id) {
        return Optional.ofNullable(users.get(id));
    }

    public Optional<User> findByEmail(String email) {
        return users.values().stream()
                .filter(user -> user.getEmail().equalsIgnoreCase(email))
                .findFirst();
    }

    public boolean existsByEmail(String email) {
        return users.values().stream()
                .anyMatch(user -> user.getEmail().equalsIgnoreCase(email));
    }

    public void save(User user) {
        users.put(user.getId(), user);
    }

    public void saveAll(List<User> userList) {
        for (User user : userList) {
            users.put(user.getId(), user);
        }
    }
}
