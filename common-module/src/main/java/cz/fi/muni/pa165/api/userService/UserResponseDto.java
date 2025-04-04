package cz.fi.muni.pa165.api.userService;

import cz.fi.muni.pa165.data.enums.UserRole;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@EqualsAndHashCode(of = "id")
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
}