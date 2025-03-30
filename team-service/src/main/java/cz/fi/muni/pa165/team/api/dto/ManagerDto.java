package cz.fi.muni.pa165.team.api.dto;

import cz.fi.muni.pa165.team.data.enums.UserRole;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Setter
@Getter
@Schema(name = "ManagerDto", description = "DTO representing a manager user (extends basic user info)")
public class ManagerDto {

    @NotNull(message = "Manager ID is required")
    @Schema(description = "ID of the manager", example = "d290f1ee-6c54-4b01-90e6-d701748f0851")
    private UUID id;

    @NotBlank(message = "First name is required")
    @Schema(description = "First name of the manager", example = "Samuel")
    private String firstName;

    @NotBlank(message = "Last name is required")
    @Schema(description = "Last name of the manager", example = "Tuka")
    private String lastName;

    @Schema(description = "Unique username", example = "sam")
    private String userName;

    @Email(message = "Not valid email format")
    @NotBlank(message = "Email is required")
    @Schema(description = "Manager email", example = "samuel.tuka@inqool.cz")
    private String email;

    @NotNull(message = "Role is required")
    @Schema(description = "User role - always MANAGER", example = "MANAGER")
    private UserRole role;

    @Valid
    @Schema(description = "Team managed by this manager (nullable if not assigned yet)")
    private TeamSimpleResponseDto team;

    @Override
    public String toString() {
        return "ManagerDto{" +
                "firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                ", userName='" + userName + '\'' +
                ", email='" + email + '\'' +
                ", role=" + role +
                ", team=" + (team != null ? team.getName() : "null") +
                '}';
    }
}