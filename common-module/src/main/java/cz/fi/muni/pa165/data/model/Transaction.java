package cz.fi.muni.pa165.data.model;

import cz.fi.muni.pa165.data.enums.TransferType;
import lombok.*;

import java.io.Serializable;
import java.util.Objects;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
@ToString
public class Transaction implements Serializable {

    private Long id;

    private Long fromTeamId;

    private Long toTeamId;

    private Long playerId;

    private Float amount;

    private TransferType transferType;

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Transaction that)) return false;
        return Objects.equals(getPlayerId(), that.getPlayerId()) &&
                Objects.equals(getFromTeamId(), that.getFromTeamId()) &&
                Objects.equals(getToTeamId(), that.getToTeamId()) &&
                Objects.equals(getAmount(), that.getAmount()) &&
                getTransferType() == that.getTransferType();
    }

    @Override
    public int hashCode() {
        return Objects.hash(getPlayerId(), getFromTeamId(), getToTeamId(), getAmount(), getTransferType());
    }
}