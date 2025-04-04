package cz.fi.muni.pa165.user.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@Schema(name = "UserLoginResponseDto", description = "Response returned after successful login")
public class UserLoginResponseDto {

    @Schema(description = "Login confirmation message", example = "Login successful")
    private String message;

    @Schema(description = "Username of the logged-in user", example = "john doe")
    private String userName;
}