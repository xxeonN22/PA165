package cz.fi.muni.pa165.user.api.dto;

import cz.fi.muni.pa165.user.data.enums.UserRole;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Schema(name = "UserDto", description = "Request object for registering and updating a user")
public class UserDto {
    @NotBlank(message = "First name is required")
    @Schema(description = "First name of the user", example = "John")
    private String firstName;

    @NotBlank(message = "Last name is required")
    @Schema(description = "Last name of the user", example = "Doe")
    private String lastName;

    @NotBlank(message = "Username is required")
    @Schema(description = "Unique username", example = "johndoe")
    private String userName;

    @Email(message = "Not valid email format")
    @NotBlank(message = "Email is required")
    @Schema(description = "Valid email address", example = "john.doe@example.com")
    private String email;

    @NotBlank(message = "Password is required")
    @Schema(description = "Password", example = "secret123")
    private String password;

    @NotNull(message = "Role is required")
    @Schema(description = "User role", example = "MANAGER")
    private UserRole role;

    @Override
    public String toString() {
        return "UserRegisterRequestDto{" +
                "firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                ", userName='" + userName + '\'' +
                ", email='" + email + '\'' +
                ", password='[PROTECTED]'" +
                ", role=" + role +
                '}';
    }
}
