package cz.fi.muni.pa165.game.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@Schema(description = "Manager summary")
public class ManagerNameDto {

    @NotBlank
    @Schema(description = "Manager's first name", example = "John")
    private String firstName;

    @NotBlank
    @Schema(description = "Manager's last name", example = "Doe")
    private String lastName;
}