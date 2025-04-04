package cz.fi.muni.pa165.game.data.model;

import lombok.*;

import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@EqualsAndHashCode(of = "teamId")
public class TeamStats {

    private UUID teamId;

    private List<PlayerStats> players;
}