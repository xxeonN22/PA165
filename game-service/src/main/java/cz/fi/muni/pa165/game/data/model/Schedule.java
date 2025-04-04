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
@EqualsAndHashCode(of = "id")
public class Schedule {

    private UUID id;

    private UUID leagueId;

    private int seasonYear;

    private List<Game> games;
}