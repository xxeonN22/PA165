package cz.fi.muni.pa165.api.commonDto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@Schema(name = "PagedResponseDto", description = "DTO representing paginated data")
public class PagedResponseDto<T> {

    @Schema(description = "List of content items for the current page")
    private List<T> content;

    @Schema(description = "Current page number (zero-based index)", example = "0")
    private int pageNumber;

    @Schema(description = "Number of items per page", example = "20")
    private int pageSize;

    @Schema(description = "Total number of elements", example = "100")
    private long totalElements;

    @Schema(description = "Total number of pages", example = "5")
    private int totalPages;

    @Schema(description = "Whether this is the last page", example = "true")
    private boolean last;
}