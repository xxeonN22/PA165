package cz.fi.muni.pa165.user.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Schema(name = "UserLoginDto", description = "Login request containing user credentials")
public class UserLoginDto {

    @Email(message = "Not valid email format")
    @NotBlank(message = "Email is required")
    @Schema(description = "Email address used to login", example = "john.doe@example.com")
    private String email;

    @NotBlank(message = "Password is required")
    @Schema(description = "User password", example = "secret123")
    private String password;

    @Override
    public String toString() {
        return "UserLoginDto{" +
                "email='" + email + '\'' +
                ", password='" + password + '\'' +
                '}';
    }
}