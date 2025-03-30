package cz.fi.muni.pa165.team.data.model;

import cz.fi.muni.pa165.team.data.enums.TransferType;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

@Setter
@Getter
public class Transaction implements Serializable {

    private UUID id;
    private Player player;
    private Team fromTeam;
    private Team toTeam;
    private Float amount;
    private TransferType transferType;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Transaction that)) return false;
        return Objects.equals(getId(), that.getId());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getId());
    }

    @Override
    public String toString() {
        return "Transaction{" +
                "id=" + id +
                ", player=" + (player != null ? player.getId() : "null") +
                ", fromTeam=" + (fromTeam != null ? fromTeam.getName() : "null") +
                ", toTeam=" + (toTeam != null ? toTeam.getName() : "null") +
                ", amount=" + amount +
                ", transferType=" + transferType +
                '}';
    }
}