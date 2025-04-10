package cz.fi.muni.pa165.api.teamService;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.util.Objects;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@Schema(name = "ManagerShortDto", description = "Basic information about the team's manager")
public class ManagerShortDto {

    @Schema(description = "ID of the manager", example = "1")
    private Long id;

    @Schema(description = "First name of the manager", example = "Samuel")
    private String firstName;

    @Schema(description = "Last name of the manager", example = "Tuka")
    private String lastName;

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof ManagerShortDto that)) return false;
        return Objects.equals(getFirstName(), that.getFirstName()) && Objects.equals(getLastName(), that.getLastName());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getFirstName(), getLastName());
    }
}