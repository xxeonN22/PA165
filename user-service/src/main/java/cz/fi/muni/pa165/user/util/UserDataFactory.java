package cz.fi.muni.pa165.user.util;

import cz.fi.muni.pa165.data.enums.UserRole;
import cz.fi.muni.pa165.user.data.Manager;
import cz.fi.muni.pa165.user.data.User;
import org.springframework.security.crypto.password.PasswordEncoder;

public class UserDataFactory {

    public static User createAdmin(String firstName, String lastName, String userName, String email, String rawPassword, PasswordEncoder encoder) {
        return User.builder()
                .firstName(firstName)
                .lastName(lastName)
                .userName(userName)
                .email(email)
                .role(UserRole.ADMIN)
                .password(encoder.encode(rawPassword))
                .build();
    }

    public static Manager createManager(String firstName, String lastName, String userName, String email, String rawPassword, PasswordEncoder encoder) {
        return Manager.builder()
                .firstName(firstName)
                .lastName(lastName)
                .userName(userName)
                .email(email)
                .password(encoder.encode(rawPassword))
                .teamId(null)
                .build();
    }
}
