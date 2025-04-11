package cz.fi.muni.pa165.data.model;

import cz.fi.muni.pa165.data.enums.PlayerPosition;
import lombok.*;

import java.io.Serializable;
import java.util.Objects;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
@ToString
public class Player implements Serializable {

    private Long id;

    private String firstName;

    private String lastName;

    private Team team;

    private Float marketValue;

    private PlayerPosition position;

    private int strength;

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Player player)) return false;
        return Objects.equals(getFirstName(), player.getFirstName()) &&
                Objects.equals(getLastName(), player.getLastName()) &&
                Objects.equals(getTeam(), player.getTeam()) &&
                Objects.equals(getMarketValue(), player.getMarketValue()) &&
                getPosition() == player.getPosition();
    }

    @Override
    public int hashCode() {
        return Objects.hash(getFirstName(), getLastName(), getTeam(), getMarketValue(), getPosition());
    }
}