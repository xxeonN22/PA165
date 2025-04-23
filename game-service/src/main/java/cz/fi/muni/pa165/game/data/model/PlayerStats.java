package cz.fi.muni.pa165.game.data.model;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class PlayerStats {

    private Long playerId;

    private int strength;
}