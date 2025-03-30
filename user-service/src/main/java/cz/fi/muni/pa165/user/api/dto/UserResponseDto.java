package cz.fi.muni.pa165.user.api.dto;

import cz.fi.muni.pa165.user.data.enums.UserRole;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Setter
@Getter
@Schema(name = "UserResponseDto", description = "Response DTO containing user profile info")
public class UserResponseDto {

    @Schema(description = "Unique user ID", example = "5a3dcd79-e191-4fee-b74e-2b956b9a0823")
    private UUID id;

    @Schema(description = "First name", example = "John")
    private String firstName;

    @Schema(description = "Last name", example = "Doe")
    private String lastName;

    @Schema(description = "Username", example = "john doe")
    private String userName;

    @Schema(description = "User email", example = "john.doe@example.com")
    private String email;

    @Schema(description = "User role", example = "MANAGER")
    private UserRole role;

    @Override
    public String toString() {
        return "UserResponseDto{" +
                "id=" + id +
                ", firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                ", userName='" + userName + '\'' +
                ", email='" + email + '\'' +
                ", role=" + role +
                '}';
    }
}