package cz.fi.muni.pa165.game.data.model;

import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
@ToString
@EqualsAndHashCode(of = "id")
public class Game {

    private UUID id;

    private UUID leagueId;

    private int seasonYear;

    private UUID firstTeamId;

    private UUID secondTeamId;

    private LocalDateTime date;

    private Result result;
}