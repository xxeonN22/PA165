package cz.fi.muni.pa165.game.util;

import cz.fi.muni.pa165.game.api.dto.*;
import cz.fi.muni.pa165.game.data.model.*;

import cz.fi.muni.pa165.data.enums.GameResult;

import java.time.LocalDateTime;
import java.util.List;

public class TestDataFactory {

    public static final Long DEFAULT_GAME_ID = 1L;
    public static final Long LEAGUE_ID = 2L;
    public static final Long FIRST_TEAM_ID = 3L;
    public static final Long SECOND_TEAM_ID = 4L;
    public static final Long PLAYER_ID = 5L;

    public static Game createGame() {
        return Game.builder()
                .id(DEFAULT_GAME_ID)
                .leagueId(LEAGUE_ID)
                .seasonYear(2025)
                .firstTeamId(FIRST_TEAM_ID)
                .secondTeamId(SECOND_TEAM_ID)
                .date(LocalDateTime.now().plusDays(3))
                .result(createResult())
                .build();
    }

    public static Result createResult() {
        return Result.builder()
                .firstTeamScore(3)
                .secondTeamScore(2)
                .result(GameResult.TEAM_ONE_WINS)
                .build();
    }

    public static GameDetailResponseDto createGameDetailResponseDto() {
        return GameDetailResponseDto.builder()
                .id(DEFAULT_GAME_ID)
                .seasonYear(2025)
                .date(LocalDateTime.now().plusDays(3))
                .result(createResultDto())
                .league(createLeagueDto())
                .firstTeam(createTeamResponseDto("HC Kometa Brno", "Jaromír", "Jágr"))
                .secondTeam(createTeamResponseDto("Sparta Praha", "Jakub", "Novák"))
                .build();
    }

    public static ResultDto createResultDto() {
        return ResultDto.builder()
                .firstTeamScore(3)
                .secondTeamScore(2)
                .result(GameResultDto.TEAM_ONE_WINS)
                .build();
    }

    public static LeagueWithoutTeamsAndIdDto createLeagueDto() {
        return LeagueWithoutTeamsAndIdDto.builder()
                .name("Tipsport Extraliga")
                .country("Czech Republic")
                .build();
    }

    public static TeamNameAndManagerDto createTeamResponseDto(String name, String firstName, String lastName) {
        return TeamNameAndManagerDto.builder()
                .name(name)
                .manager(ManagerNameDto.builder().firstName(firstName).lastName(lastName).build())
                .build();
    }

    public static ScheduleMatchRequestDto createScheduleMatchRequestDto() {
        return ScheduleMatchRequestDto.builder()
                .firstTeamId(FIRST_TEAM_ID)
                .secondTeamId(SECOND_TEAM_ID)
                .scheduledTime(LocalDateTime.now().plusDays(5))
                .leagueId(LEAGUE_ID)
                .seasonYear(2025)
                .build();
    }

    public static ScheduleRequestDto createScheduleRequestDto() {
        return ScheduleRequestDto.builder()
                .leagueId(LEAGUE_ID)
                .seasonYear(2025)
                .build();
    }

    public static RetrieveUpcomingMatchesRequestDto createRetrieveUpcomingMatchesRequestDto(Long teamId) {
        return RetrieveUpcomingMatchesRequestDto.builder()
                .leagueId(LEAGUE_ID)
                .seasonYear(2025)
                .teamId(teamId)
                .build();
    }

    public static UpdateResultRequestDto createUpdateResultRequestDto() {
        return UpdateResultRequestDto.builder()
                .result(createResultDto())
                .build();
    }

    public static Schedule createScheduleWithOneGame() {
        return Schedule.builder()
                .id(1L)
                .leagueId(LEAGUE_ID)
                .seasonYear(2025)
                .games(List.of(createGame()))
                .build();
    }

    public static TeamStats createTeamStats() {
        return TeamStats.builder()
                .teamId(FIRST_TEAM_ID)
                .players(List.of(createPlayerStats()))
                .build();
    }

    public static PlayerStats createPlayerStats() {
        return PlayerStats.builder()
                .playerId(PLAYER_ID)
                .strength(90)
                .build();
    }
}