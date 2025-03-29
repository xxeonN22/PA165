package cz.fi.muni.pa165.user.util;

import cz.fi.muni.pa165.user.api.dto.UserDto;
import cz.fi.muni.pa165.user.api.dto.UserResponseDto;
import cz.fi.muni.pa165.user.data.enums.UserRole;
import cz.fi.muni.pa165.user.data.model.User;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class TestDataFactory {

    public static final UUID DEFAULT_ID = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
    public static final String EMAIL = "john.doe@example.com";

    public static UserDto createUserDto() {
        UserDto dto = new UserDto();
        dto.setFirstName("John");
        dto.setLastName("Doe");
        dto.setUserName("johndoe");
        dto.setEmail("john.doe@example.com");
        dto.setPassword("secret123");
        dto.setRole(UserRole.MANAGER);
        return dto;
    }

    public static User createUserEntity() {
        User user = new User();
        user.setId(DEFAULT_ID);
        user.setFirstName("John");
        user.setLastName("Doe");
        user.setUserName("johndoe");
        user.setEmail("john.doe@example.com");
        user.setPassword("hashedPassword");
        user.setRole(UserRole.MANAGER);
        return user;
    }

    public static UserResponseDto createUserResponseDto() {
        UserResponseDto dto = new UserResponseDto();
        dto.setId(DEFAULT_ID);
        dto.setFirstName("John");
        dto.setLastName("Doe");
        dto.setUserName("johndoe");
        dto.setEmail("john.doe@example.com");
        dto.setRole(UserRole.MANAGER);
        return dto;
    }
}
