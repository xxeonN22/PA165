package cz.fi.muni.pa165.game.util;

import cz.fi.muni.pa165.game.api.dto.*;
import cz.fi.muni.pa165.game.data.model.*;

import cz.fi.muni.pa165.data.enums.GameResult;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class TestDataFactory {

    public static final UUID DEFAULT_GAME_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");
    public static final UUID LEAGUE_ID = UUID.fromString("22222222-2222-2222-2222-222222222222");
    public static final UUID FIRST_TEAM_ID = UUID.fromString("33333333-3333-3333-3333-333333333333");
    public static final UUID SECOND_TEAM_ID = UUID.fromString("44444444-4444-4444-4444-444444444444");
    public static final UUID PLAYER_ID = UUID.fromString("55555555-5555-5555-5555-555555555555");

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

    public static RetrieveUpcomingMatchesRequestDto createRetrieveUpcomingMatchesRequestDto(UUID teamId) {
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
                .id(UUID.randomUUID())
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