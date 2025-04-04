package cz.fi.muni.pa165.user.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@Schema(name = "UpdateUserRequestDto", description = "Request object for updating a user")
public class UserUpdateRequestDto {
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
}
