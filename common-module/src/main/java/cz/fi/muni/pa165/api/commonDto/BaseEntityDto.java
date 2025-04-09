package cz.fi.muni.pa165.api.commonDto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@Schema(name = "BaseEntityDto", description = "Base DTO containing common metadata")
public class BaseEntityDto {

    @Schema(description = "Unique identifier", example = "1")
    private Long id;

    @Schema(description = "Timestamp when the entity was created")
    private Instant createdAt;

    @Schema(description = "Timestamp when the entity was last edited")
    private Instant editedAt;

    @Schema(description = "Timestamp when the entity was soft-deleted (null if active)")
    private Instant deletedAt;
}