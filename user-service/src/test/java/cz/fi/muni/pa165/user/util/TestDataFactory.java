package cz.fi.muni.pa165.user.util;

import cz.fi.muni.pa165.api.userService.UserResponseDto;
import cz.fi.muni.pa165.data.enums.UserRole;
import cz.fi.muni.pa165.data.model.User;
import cz.fi.muni.pa165.user.api.dto.UserLoginRequestDto;
import cz.fi.muni.pa165.user.api.dto.UserLoginResponseDto;
import cz.fi.muni.pa165.user.api.dto.UserRegisterRequestDto;
import cz.fi.muni.pa165.user.api.dto.UserUpdateRequestDto;

public class TestDataFactory {

    public static final Long DEFAULT_ID = 1L;
    public static final String DEFAULT_FIRST_NAME = "Samuel";
    public static final String DEFAULT_LAST_NAME = "Tuka";
    public static final String DEFAULT_USER_NAME = "sam22";
    public static final String DEFAULT_EMAIL = "samueltuka1@gmail.com";
    public static final String DEFAULT_PASSWORD = "secret123";

    public static User createCustomUser(String firstName, String lastName, String userName, String email, String password) {
        return User.builder()
                .firstName(firstName)
                .lastName(lastName)
                .userName(userName)
                .email(email)
                .password(password)
                .role(UserRole.MANAGER)
                .build();
    }

    public static User createUserEntity() {
        return User.builder()
                .firstName(DEFAULT_FIRST_NAME)
                .lastName(DEFAULT_LAST_NAME)
                .userName(DEFAULT_USER_NAME)
                .email(DEFAULT_EMAIL)
                .password(DEFAULT_PASSWORD)
                .role(UserRole.MANAGER)
                .build();
    }

    public static User createAnotherUserEntity() {
        return User.builder()
                .firstName("Viki")
                .lastName("Kot")
                .userName("vikikot")
                .email("vikikot@gmail.com")
                .password("123456")
                .role(UserRole.MANAGER)
                .build();
    }

    public static User createAdminUserEntity() {
        return User.builder()
                .firstName("Becky")
                .lastName("Tukova")
                .userName("beckyt")
                .email("beckyt@gmail.com")
                .password("admin123")
                .role(UserRole.ADMIN)
                .build();
    }

    public static UserRegisterRequestDto createUserRegisterRequestDto() {
        return UserRegisterRequestDto.builder()
                .firstName(DEFAULT_FIRST_NAME)
                .lastName(DEFAULT_LAST_NAME)
                .userName(DEFAULT_USER_NAME)
                .email(DEFAULT_EMAIL)
                .password(DEFAULT_PASSWORD)
                .build();
    }

    public static UserUpdateRequestDto createUpdateUserRequestDto() {
        return UserUpdateRequestDto.builder()
                .firstName(DEFAULT_FIRST_NAME)
                .lastName(DEFAULT_LAST_NAME)
                .userName(DEFAULT_USER_NAME)
                .email(DEFAULT_EMAIL)
                .build();
    }

    public static UserLoginRequestDto createUserLoginDto() {
        return UserLoginRequestDto.builder()
                .email(DEFAULT_EMAIL)
                .password(DEFAULT_PASSWORD)
                .build();
    }

    public static UserResponseDto createUserResponseDto() {
        return UserResponseDto.builder()
                .id(DEFAULT_ID)
                .firstName(DEFAULT_FIRST_NAME)
                .lastName(DEFAULT_LAST_NAME)
                .userName(DEFAULT_USER_NAME)
                .email(DEFAULT_EMAIL)
                .role(UserRole.MANAGER)
                .build();
    }

    public static UserLoginResponseDto createUserLoginResponseDto() {
        return UserLoginResponseDto.builder()
                .message("Login successful")
                .userName(DEFAULT_USER_NAME)
                .build();
    }
}