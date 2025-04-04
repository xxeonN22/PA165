package cz.fi.muni.pa165.user.util;

import cz.fi.muni.pa165.api.userService.UserResponseDto;
import cz.fi.muni.pa165.data.enums.UserRole;
import cz.fi.muni.pa165.user.api.dto.UserLoginRequestDto;
import cz.fi.muni.pa165.user.api.dto.UserRegisterRequestDto;
import cz.fi.muni.pa165.user.api.dto.UserUpdateRequestDto;
import cz.fi.muni.pa165.user.data.model.User;

import java.util.UUID;

public class TestDataFactory {

    public static final UUID DEFAULT_ID = UUID.fromString("5a3dcd79-e191-4fee-b74e-2b956b9a0823");

    public static User createUserEntity() {
        return User.builder()
                .id(DEFAULT_ID)
                .firstName("John")
                .lastName("Doe")
                .userName("johndoe")
                .email("john.doe@example.com")
                .password("secret123")
                .role(UserRole.MANAGER)
                .build();
    }

    public static User createAdminUserEntity() {
        return User.builder()
                .id(UUID.randomUUID())
                .firstName("Alice")
                .lastName("Wonderland")
                .userName("alice.admin")
                .email("alice@example.com")
                .password("admin123")
                .role(UserRole.ADMIN)
                .build();
    }

    public static UserRegisterRequestDto createUserRegisterRequestDto() {
        return UserRegisterRequestDto.builder()
                .firstName("John")
                .lastName("Doe")
                .userName("johndoe")
                .email("john.doe@example.com")
                .password("secret123")
                .build();
    }

    public static UserUpdateRequestDto createUpdateUserRequestDto() {
        return UserUpdateRequestDto.builder()
                .firstName("Johnny")
                .lastName("Doe")
                .userName("johnnydoe")
                .email("johnny.doe@example.com")
                .build();
    }

    public static UserLoginRequestDto createUserLoginDto() {
        return UserLoginRequestDto.builder()
                .email("john.doe@example.com")
                .password("secret123")
                .build();
    }

    public static UserResponseDto createUserResponseDto() {
        return UserResponseDto.builder()
                .id(DEFAULT_ID)
                .firstName("John")
                .lastName("Doe")
                .userName("johndoe")
                .email("john.doe@example.com")
                .role(UserRole.MANAGER)
                .build();
    }
}
