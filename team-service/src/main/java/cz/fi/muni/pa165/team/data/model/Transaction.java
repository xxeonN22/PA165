package cz.fi.muni.pa165.team.data.model;

import cz.fi.muni.pa165.team.data.enums.TransferType;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

public class Transaction implements Serializable {

    private UUID id;
    private Player player;
    private Team fromTeam;
    private Team toTeam;
    private Float amount;
    private TransferType transferType;

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public Player getPlayer() {
        return player;
    }

    public void setPlayer(Player player) {
        this.player = player;
    }

    public Team getFromTeam() {
        return fromTeam;
    }

    public void setFromTeam(Team fromTeam) {
        this.fromTeam = fromTeam;
    }

    public Team getToTeam() {
        return toTeam;
    }

    public void setToTeam(Team toTeam) {
        this.toTeam = toTeam;
    }

    public Float getAmount() {
        return amount;
    }

    public void setAmount(Float amount) {
        this.amount = amount;
    }

    public TransferType getTransferType() {
        return transferType;
    }

    public void setTransferType(TransferType transferType) {
        this.transferType = transferType;
    }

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