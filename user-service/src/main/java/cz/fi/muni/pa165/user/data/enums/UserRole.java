package cz.fi.muni.pa165.user.data.enums;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Type of user role", example = "MANAGER", allowableValues = {"ADMIN", "MANAGER"})
public enum UserRole {
    ADMIN,
    MANAGER
}