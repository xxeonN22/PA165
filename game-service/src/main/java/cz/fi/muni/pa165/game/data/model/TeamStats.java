package cz.fi.muni.pa165.game.data.model;

import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class TeamStats {

    private Long teamId;

    private List<PlayerStats> players;
}