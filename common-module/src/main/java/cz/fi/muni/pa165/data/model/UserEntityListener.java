package cz.fi.muni.pa165.data.model;

import cz.fi.muni.pa165.data.enums.UserRole;
import jakarta.persistence.PrePersist;

public class UserEntityListener {

    @PrePersist
    public void assignDefaultRole(User user) {
        if (user.getRole() == null) {
            user.setRole(UserRole.MANAGER);
        }
    }
}