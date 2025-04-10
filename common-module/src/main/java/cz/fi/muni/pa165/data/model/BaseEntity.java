package cz.fi.muni.pa165.data.model;

import lombok.*;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class BaseEntity {

    private Long id;

    private Instant createdAt;

    private Instant editedAt;

    private Instant deletedAt;
}