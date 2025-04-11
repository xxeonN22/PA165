package cz.fi.muni.pa165.api.teamService;

import cz.fi.muni.pa165.api.commonDto.ReferenceEntityDto;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.util.Objects;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder(toBuilder = true)
@ToString(callSuper = true)
@Schema(name = "ManagerShortDto", description = "Basic information about the team's manager")
public class ManagerShortDto extends ReferenceEntityDto {

    @Schema(description = "First name of the manager", example = "Samuel")
    private String firstName;

    @Schema(description = "Last name of the manager", example = "Tuka")
    private String lastName;

    public boolean equals(Object o) {
        if (!(o instanceof ManagerShortDto that)) return false;
        return Objects.equals(getFirstName(), that.getFirstName()) && Objects.equals(getLastName(), that.getLastName());
    }

    public int hashCode() {
        return Objects.hash(getFirstName(), getLastName());
    }
}