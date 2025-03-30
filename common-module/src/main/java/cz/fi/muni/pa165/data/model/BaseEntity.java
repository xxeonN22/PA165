package cz.fi.muni.pa165.data.model;

import lombok.*;

import java.time.OffsetDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class BaseEntity {

    private UUID id;
    private OffsetDateTime createdAt;
    private OffsetDateTime editedAt;
    private OffsetDateTime deletedAt;
}