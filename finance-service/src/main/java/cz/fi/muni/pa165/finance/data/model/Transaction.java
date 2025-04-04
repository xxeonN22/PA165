package cz.fi.muni.pa165.finance.data.model;

import cz.fi.muni.pa165.data.enums.TransferType;
import lombok.*;

import java.io.Serializable;
import java.time.Instant;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@EqualsAndHashCode(of = "id")
public class Transaction implements Serializable {

    private UUID id;

    private UUID fromTeamId;

    private UUID toTeamId;

    private UUID playerId;

    private Float amount;

    private TransferType transferType;

    private Instant timestamp;
}