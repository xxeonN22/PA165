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

    private Player player;

    private Team fromTeam;

    private Team toTeam;

    private Float amount;

    private TransferType transferType;

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Transaction that)) return false;
        return Objects.equals(getPlayer(), that.getPlayer()) &&
                Objects.equals(getFromTeam(), that.getFromTeam()) &&
                Objects.equals(getToTeam(), that.getToTeam()) &&
                Objects.equals(getAmount(), that.getAmount()) &&
                getTransferType() == that.getTransferType();
    }

    @Override
    public int hashCode() {
        return Objects.hash(getPlayer(), getFromTeam(), getToTeam(), getAmount(), getTransferType());
    }
}