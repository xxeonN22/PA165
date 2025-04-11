package cz.fi.muni.pa165.data.model;

import cz.fi.muni.pa165.data.enums.PlayerPosition;
import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Objects;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
@ToString
@Entity
@Table(name = "players")
public class Player implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "first_name", nullable = false)
    private String firstName;

    @Column(name = "last_name", nullable = false)
    private String lastName;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "team_id")
    @ToString.Exclude
    private Team team;

    @Column(name = "market_value", nullable = false)
    private BigDecimal marketValue;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PlayerPosition position;

    @Column(nullable = false)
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