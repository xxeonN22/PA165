package cz.fi.muni.pa165.api.commonDto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.time.OffsetDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(name = "BaseEntityDto", description = "Base DTO containing common metadata")
public class BaseEntityDto {

    @Schema(description = "Unique identifier", example = "550e8400-e29b-41d4-a716-446655440000")
    private UUID id;

    @Schema(description = "Timestamp when the entity was created")
    private OffsetDateTime createdAt;

    @Schema(description = "Timestamp when the entity was last edited")
    private OffsetDateTime editedAt;

    @Schema(description = "Timestamp when the entity was deleted (if applicable)")
    private OffsetDateTime deletedAt;
}
