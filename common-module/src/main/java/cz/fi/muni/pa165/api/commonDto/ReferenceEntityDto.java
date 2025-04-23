package cz.fi.muni.pa165.api.commonDto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder(toBuilder = true)
@ToString(callSuper = true)
@Schema(name = "ReferenceEntityDto", description = "Lightweight DTO with just an ID reference")
public class ReferenceEntityDto {

    @Schema(description = "Unique identifier", example = "1")
    private Long id;
}