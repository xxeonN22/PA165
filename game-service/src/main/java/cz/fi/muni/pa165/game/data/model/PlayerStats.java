package cz.fi.muni.pa165.game.data.model;

import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@EqualsAndHashCode(of = "playerId")
public class PlayerStats {

    private UUID playerId;

    private int strength;
}