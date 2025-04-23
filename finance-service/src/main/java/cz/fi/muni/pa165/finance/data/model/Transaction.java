package cz.fi.muni.pa165.finance.data.model;

import cz.fi.muni.pa165.data.enums.TransferType;
import cz.fi.muni.pa165.data.model.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Objects;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder(toBuilder = true)
@ToString(callSuper = true)
@Entity
@Table(name = "transactions")
public class Transaction extends BaseEntity implements Serializable {

    @Column(name = "from_team_id", nullable = false)
    private Long fromTeamId;

    @Column(name = "to_team_id", nullable = false)
    private Long toTeamId;

    @Column(name = "player_id", nullable = false)
    private Long playerId;

    @Column(nullable = false)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(name = "transfer_type", nullable = false)
    private TransferType transferType;

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Transaction that)) return false;
        return Objects.equals(getFromTeamId(), that.getFromTeamId()) &&
                Objects.equals(getToTeamId(), that.getToTeamId()) &&
                Objects.equals(getPlayerId(), that.getPlayerId()) &&
                Objects.equals(getAmount(), that.getAmount()) &&
                getTransferType() == that.getTransferType();
    }

    @Override
    public int hashCode() {
        return Objects.hash(getFromTeamId(), getToTeamId(), getPlayerId(), getAmount(), getTransferType());
    }
}