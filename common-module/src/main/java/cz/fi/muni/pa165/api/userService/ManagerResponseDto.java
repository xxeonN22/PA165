package cz.fi.muni.pa165.api.userService;

import cz.fi.muni.pa165.api.commonDto.ReferenceEntityDto;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.util.Objects;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@ToString(callSuper = true)
@Schema(name = "ManagerResponseDto", description = "Response DTO containing user profile info")
public class ManagerResponseDto extends ReferenceEntityDto {

    @Schema(description = "First name", example = "John")
    private String firstName;

    @Schema(description = "Last name", example = "Doe")
    private String lastName;

    @Schema(description = "User email", example = "john.doe@example.com")
    private String email;

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof ManagerResponseDto that)) return false;
        return Objects.equals(getEmail(), that.getEmail());
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(getEmail());
    }
}