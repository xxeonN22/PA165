package cz.fi.muni.pa165.game;

import cz.fi.muni.pa165.api.playerService.PlayerWithStatsOnlyResponseDto;
import cz.fi.muni.pa165.api.teamService.TeamPlayersStatsResponseDto;
import cz.fi.muni.pa165.api.teamService.TeamSimpleResponseDto;
import cz.fi.muni.pa165.data.enums.GameResult;
import cz.fi.muni.pa165.game.data.model.GameMatchResult;
import cz.fi.muni.pa165.game.data.model.Match;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class TestDataFactory {

    public static final String LEAGUE_ID = "123e4567-e89b-12d3-a456-426614174000";
    public static final String TEAM_ONE_ID = "123e4567-e89b-12d3-a456-426614174001";
    public static final String TEAM_TWO_ID = "123e4567-e89b-12d3-a456-426614174002";
    public static final String TEAM_THREE_ID = "123e4567-e89b-12d3-a456-426614174003";

    public static Match createMatch(String teamOneId, String teamTwoId, String leagueId, boolean isFinished) {
        Match match = new Match();
        match.setId(UUID.randomUUID());
        match.setTeamOneId(UUID.fromString(teamOneId));
        match.setTeamTwoId(UUID.fromString(teamTwoId));
        match.setLeagueId(UUID.fromString(leagueId));
        match.setStartTime(isFinished ? LocalDateTime.now().minusDays(1) : LocalDateTime.now().plusDays(1));
        if (isFinished) {
            int teamOneScore = (int) (Math.random() * 5);
            int teamTwoScore = (int) (Math.random() * 5);
            match.setGameMatchResult(createResult(
                    UUID.fromString(teamOneId),
                    UUID.fromString(teamTwoId),
                    teamOneScore,
                    teamTwoScore
            ));
        } else {
            match.setGameMatchResult(null);
        }
        return match;
    }

    public static GameMatchResult createResult(UUID teamOneId, UUID teamTwoId, int teamOneScore, int teamTwoScore) {
        GameMatchResult result = new GameMatchResult();
        result.setId(UUID.randomUUID());
        result.setTeamOneScore(teamOneScore);
        result.setTeamTwoScore(teamTwoScore);
        result.setResult(
                teamOneScore > teamTwoScore ? GameResult.TEAM_ONE_WINS :
                        teamOneScore < teamTwoScore ? GameResult.TEAM_TWO_WINS : GameResult.DRAW
        );

        return result;
    }

    public static TeamSimpleResponseDto createTeamSimpleResponseDto(String id, String name) {
        TeamSimpleResponseDto team = new TeamSimpleResponseDto();
        team.setId(UUID.fromString(id));
        team.setName(name);
        return team;
    }

    public PlayerWithStatsOnlyResponseDto createPlayerWithStatsOnlyResponseDto(UUID playerId, Integer playerStrength) {
        PlayerWithStatsOnlyResponseDto player = new PlayerWithStatsOnlyResponseDto();
        player.setId(playerId);
        player.setStrength(playerStrength);
        return player;
    }

    public static TeamPlayersStatsResponseDto createTeamPlayersStatsResponseDto(UUID teamId, List<PlayerWithStatsOnlyResponseDto> players) {
        TeamPlayersStatsResponseDto team = new TeamPlayersStatsResponseDto();
        team.setPlayers(players);
        return team;
    }
}
