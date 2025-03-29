package cz.fi.muni.pa165.user.api.dto;

public class UserLoginResponseDto {

    private String message;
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
