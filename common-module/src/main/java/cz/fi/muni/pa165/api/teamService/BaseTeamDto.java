package cz.fi.muni.pa165.api.teamService;

import cz.fi.muni.pa165.api.commonDto.ReferenceEntityDto;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.util.Objects;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder(toBuilder = true)
@ToString(callSuper = true)
@Schema(name = "BaseTeamDto", description = "Basic team structure with ID, name, and budget")
public class BaseTeamDto extends ReferenceEntityDto {

    @Schema(description = "Name of the team", example = "HC Košice")
    private String name;

    @Schema(description = "Budget of the team", example = "1200000.0")
    private BigDecimal budget;

    public boolean equals(Object o) {
        if (!(o instanceof BaseTeamDto that)) return false;
        return Objects.equals(getName(), that.getName()) && Objects.equals(getBudget(), that.getBudget());
    }

    public int hashCode() {
        return Objects.hash(getName(), getBudget());
    }
}