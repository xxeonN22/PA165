package cz.fi.muni.pa165.api.commonDto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@ToString(callSuper = true)
@Schema(name = "BaseEntityDto", description = "Base DTO containing common metadata")
public class BaseEntityDto extends ReferenceEntityDto {

    @Schema(description = "Timestamp when the entity was created")
    private Instant createdAt;

    @Schema(description = "Timestamp when the entity was last edited")
    private Instant editedAt;

    @Schema(description = "Timestamp when the entity was soft-deleted (null if active)")
    private Instant deletedAt;
}