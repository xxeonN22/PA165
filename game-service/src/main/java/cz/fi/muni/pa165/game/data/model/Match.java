package cz.fi.muni.pa165.game.data.model;


import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@NoArgsConstructor
@Data
@Getter
@Setter
public class Match {

    private UUID id;
    private UUID teamOneId;
    private UUID teamTwoId;
    private UUID leagueId;
    private LocalDateTime startTime;
    private GameMatchResult gameMatchResult;


}
