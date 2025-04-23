package cz.fi.muni.pa165.api.teamService;

import cz.fi.muni.pa165.api.commonDto.ReferenceEntityDto;
import cz.fi.muni.pa165.data.enums.UserRole;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.util.Objects;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder(toBuilder = true)
@ToString(callSuper = true)
@Schema(name = "ManagerDto", description = "DTO representing a manager user (extends basic user info)")
public class ManagerDto extends ReferenceEntityDto {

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

    public boolean equals(Object o) {
        if (!(o instanceof ManagerDto that)) return false;
        return Objects.equals(getEmail(), that.getEmail());
    }

    public int hashCode() {
        return Objects.hashCode(getEmail());
    }
}