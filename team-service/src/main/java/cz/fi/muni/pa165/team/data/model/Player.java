package cz.fi.muni.pa165.team.data.model;

import cz.fi.muni.pa165.team.data.enums.PlayerPosition;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

@Setter
@Getter
public class Player implements Serializable {

    private UUID id;
    private String firstName;
    private String lastName;
    private Team team;
    private Float marketValue;
    private PlayerPosition position;
    private int strength;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Player player)) return false;
        return Objects.equals(getId(), player.getId());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getId());
    }

    @Override
    public String toString() {
        return "Player{" +
                "id=" + id +
                ", firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                ", team=" + (team != null ? team.getName() : "null") +
                ", marketValue=" + marketValue +
                ", position=" + position +
                ", strength=" + strength +
                '}';
    }
}
