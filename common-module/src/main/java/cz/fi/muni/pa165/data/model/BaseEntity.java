package cz.fi.muni.pa165.data.model;

import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@EqualsAndHashCode(of = "id")
public class BaseEntity {

    private UUID id;

    private Instant createdAt;

    private Instant editedAt;

    private Instant deletedAt;
}