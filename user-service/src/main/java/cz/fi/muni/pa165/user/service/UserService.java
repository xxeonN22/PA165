package cz.fi.muni.pa165.user.service;

import cz.fi.muni.pa165.user.data.model.User;

import java.util.UUID;

public interface UserService {
    User register(User user);

    boolean authenticate(String email, String password);

    User findById(UUID id);

    User update(UUID id, User updatedUser);
}