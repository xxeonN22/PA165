package cz.fi.muni.pa165.user.util;

import cz.fi.muni.pa165.api.userService.UserResponseDto;
import cz.fi.muni.pa165.data.enums.UserRole;
import cz.fi.muni.pa165.user.api.dto.UserLoginRequestDto;
import cz.fi.muni.pa165.user.api.dto.UserRegisterRequestDto;
import cz.fi.muni.pa165.user.api.dto.UserUpdateRequestDto;
import cz.fi.muni.pa165.user.data.model.User;

public class TestDataFactory {

    public static final Long DEFAULT_ID = 1L;

    public static User createUserEntity() {
        User user = User.builder()
                .firstName("John")
                .lastName("Doe")
                .userName("johndoe")
                .email("john.doe@example.com")
                .password("secret123")
                .role(UserRole.MANAGER)
                .build();
        user.setId(DEFAULT_ID);
        return user;
    }

    public static User createAdminUserEntity() {
        User user = User.builder()
                .firstName("Alice")
                .lastName("Wonderland")
                .userName("alice.admin")
                .email("alice@example.com")
                .password("admin123")
                .role(UserRole.ADMIN)
                .build();
        user.setId(2L);
        return user;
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
