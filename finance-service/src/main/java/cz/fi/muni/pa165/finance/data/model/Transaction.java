package cz.fi.muni.pa165.finance.data.model;

import cz.fi.muni.pa165.data.enums.TransferType;
import lombok.*;

import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class Transaction implements Serializable {

    private Long id;

    private Long fromTeamId;

    private Long toTeamId;

    private Long playerId;

    private Float amount;

    private TransferType transferType;

    private Instant timestamp;

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Transaction that)) return false;
        return Objects.equals(getFromTeamId(), that.getFromTeamId()) && Objects.equals(getToTeamId(), that.getToTeamId()) && Objects.equals(getPlayerId(), that.getPlayerId()) && Objects.equals(getAmount(), that.getAmount()) && getTransferType() == that.getTransferType();
    }

    @Override
    public int hashCode() {
        return Objects.hash(getFromTeamId(), getToTeamId(), getPlayerId(), getAmount(), getTransferType());
    }
}