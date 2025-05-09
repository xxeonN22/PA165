package cz.fi.muni.pa165.user.util;

import cz.fi.muni.pa165.api.userService.ManagerResponseDto;
import cz.fi.muni.pa165.data.enums.UserRole;
import cz.fi.muni.pa165.user.api.dto.ManagerCreateDto;
import cz.fi.muni.pa165.user.data.Manager;

public class TestDataFactory {

    public static final Long DEFAULT_ID = 1L;
    public static final String DEFAULT_FIRST_NAME = "Samuel";
    public static final String DEFAULT_LAST_NAME = "Tuka";
    public static final String DEFAULT_EMAIL = "samueltuka1@gmail.com";

    public static Manager createCustomManager(String firstName, String lastName, String userName, String email, String password) {
        return Manager.builder()
                .firstName(firstName)
                .lastName(lastName)
                .email(email)
                .build();
    }

    public static Manager createManagerEntity() {
        return Manager.builder()
                .firstName("Viki")
                .lastName("Kot")
                .email("vikikot@gmail.com")
                .build();
    }

    public static Manager createAnotherManagerEntity() {
        return Manager.builder()
                .firstName("Samuel")
                .lastName("Tuka")
                .email("tuka@gmail.com")
                .build();
    }

    public static ManagerCreateDto createUserRegisterRequestDto() {
        return ManagerCreateDto.builder()
                .firstName(DEFAULT_FIRST_NAME)
                .lastName(DEFAULT_LAST_NAME)
                .email(DEFAULT_EMAIL)
                .build();
    }

    public static ManagerResponseDto createUserResponseDto() {
        return ManagerResponseDto.builder()
                .id(DEFAULT_ID)
                .firstName(DEFAULT_FIRST_NAME)
                .lastName(DEFAULT_LAST_NAME)
                .email(DEFAULT_EMAIL)
                .build();
    }
}