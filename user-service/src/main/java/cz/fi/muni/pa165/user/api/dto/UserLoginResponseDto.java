package cz.fi.muni.pa165.user.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "UserLoginResponseDto", description = "Response returned after successful login")
public class UserLoginResponseDto {

    @Schema(description = "Login confirmation message", example = "Login successful")
    private String message;

    @Schema(description = "Username of the logged-in user", example = "john doe")
    private String userName;

    public UserLoginResponseDto(String message, String userName) {
        this.message = message;
        this.userName = userName;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }
}
