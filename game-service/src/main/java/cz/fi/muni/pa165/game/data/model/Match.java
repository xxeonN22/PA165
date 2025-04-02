package cz.fi.muni.pa165.game.data.model;


import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
public class Match {

    private UUID id;
    private UUID teamOneId;
    private UUID teamTwoId;
    private UUID leagueId;
    private String location;
    private LocalDateTime startTime;
    private MatchResult matchResult;
}
