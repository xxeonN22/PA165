package cz.fi.muni.pa165.team.util;

import cz.fi.muni.pa165.api.financeService.BudgetResponseDto;
import cz.fi.muni.pa165.api.playerService.PlayerResponseDto;
import cz.fi.muni.pa165.api.teamService.*;
import cz.fi.muni.pa165.api.userService.UserResponseDto;
import cz.fi.muni.pa165.data.enums.PlayerPosition;
import cz.fi.muni.pa165.data.enums.UserRole;
import cz.fi.muni.pa165.team.api.dto.*;
import cz.fi.muni.pa165.team.data.EuropeChampionsLeague;
import cz.fi.muni.pa165.team.data.Team;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Set;

public class TestDataFactory {

    public static final Long DEFAULT_TEAM_ID = 1L;
    public static final Long DEFAULT_PLAYER_ID = 2L;
    public static final Long DEFAULT_MANAGER_ID = 3L;
    public static final Long DEFAULT_LEAGUE_ID = 4L;
    public static final Long DEFAULT_BUDGET_ID = 5L;

    public static final String DEFAULT_TEAM_NAME = "HC Košice";
    public static final String DEFAULT_LEAGUE_NAME = "Tipsport Extraliga";
    public static final String DEFAULT_COUNTRY = "Slovakia";

    public static final String DEFAULT_FIRST_NAME = "Samuel";
    public static final String DEFAULT_LAST_NAME = "Tuka";
    public static final String DEFAULT_USERNAME = "sam22";
    public static final String DEFAULT_EMAIL = "samueltuka1@gmail.com";
    public static final String DEFAULT_PASSWORD = "test123";

    public static final BigDecimal DEFAULT_BUDGET = BigDecimal.valueOf(2_000_000);
    public static final BigDecimal DEFAULT_MARKET_VALUE = BigDecimal.valueOf(1_500_000);
    public static final int DEFAULT_STRENGTH = 85;

//    public static Manager createManager() {
//        return Manager.builder()
//                .firstName(DEFAULT_FIRST_NAME)
//                .lastName(DEFAULT_LAST_NAME)
//                .userName(DEFAULT_USERNAME)
//                .email(DEFAULT_EMAIL)
//                .password(DEFAULT_PASSWORD)
//                .role(UserRole.MANAGER)
//                .build();
//    }
//
//    public static Manager createAssignedManager(Long teamId) {
//        return createManager().toBuilder()
//                .id(DEFAULT_MANAGER_ID)
//                .teamId(teamId)
//                .build();
//    }

    public static UserResponseDto createUserResponseDto(Long id) {
        return UserResponseDto.builder()
                .id(id)
                .firstName(DEFAULT_FIRST_NAME)
                .lastName(DEFAULT_LAST_NAME)
                .role(UserRole.MANAGER)
                .build();
    }

    public static BaseTeamDto createBaseTeamDtoFromCreateRequest(CreateTeamRequestDto requestDto) {
        return createBaseTeamDto(DEFAULT_TEAM_ID, requestDto.getName(), requestDto.getInitialBudgetAmount());
    }

    public static ManagerShortDto createManagerShortDto() {
        return ManagerShortDto.builder()
                .id(DEFAULT_MANAGER_ID)
                .firstName(DEFAULT_FIRST_NAME)
                .lastName(DEFAULT_LAST_NAME)
                .build();
    }

    public static Team createTeam(String name) {
        return Team.builder()
                .name(name)
                .build();
    }

    public static Team createAvailableTeam() {
        return createTeam(DEFAULT_TEAM_NAME).toBuilder()
                .id(DEFAULT_TEAM_ID)
                .managerId(null)
                .deletedAt(null)
                .build();
    }

    public static Team createDeletedTeam() {
        return createTeam(DEFAULT_TEAM_NAME).toBuilder()
                .id(2L)
                .managerId(null)
                .deletedAt(Instant.now())
                .build();
    }

    public static TeamSimpleResponseDto createTeamSimpleDto(Long id) {
        return TeamSimpleResponseDto.builder()
                .id(id)
                .build();
    }

    public static EuropeChampionsLeague createLeague() {
        return EuropeChampionsLeague.builder()
                .name(DEFAULT_LEAGUE_NAME)
                .country(DEFAULT_COUNTRY)
                .teams(Set.of())
                .build();
    }

    public static EuropeChampionsLeague createActiveLeague() {
        return createLeague().toBuilder()
                .id(DEFAULT_LEAGUE_ID)
                .deletedAt(null)
                .build();
    }

    public static EuropeChampionsLeague createDeletedLeague() {
        return createActiveLeague().toBuilder()
                .deletedAt(Instant.now())
                .build();
    }

    public static EuropeChampionsLeague createOtherLeague() {
        return EuropeChampionsLeague.builder()
                .id(999L)
                .name("Other League")
                .country("Germany")
                .build();
    }

    public static LeagueWithoutTeamsDto createDefaultLeagueDto() {
        return createLeagueWithoutTeamsDto(DEFAULT_LEAGUE_ID, DEFAULT_LEAGUE_NAME, DEFAULT_COUNTRY);
    }

    public static LeagueWithoutTeamsDto createLeagueWithoutTeamsDto(Long id, String name, String country) {
        return LeagueWithoutTeamsDto.builder()
                .id(id)
                .name(name)
                .country(country)
                .build();
    }

    public static PlayerResponseDto createPlayerResponseDto(Long id) {
        return PlayerResponseDto.builder()
                .id(id)
                .firstName(DEFAULT_FIRST_NAME)
                .lastName(DEFAULT_LAST_NAME)
                .marketValue(DEFAULT_MARKET_VALUE)
                .position(PlayerPosition.DEFENDER)
                .strength(DEFAULT_STRENGTH)
                .build();
    }

    public static PlayerShortDto createDefaultPlayerShortDto() {
        return PlayerShortDto.builder()
                .id(DEFAULT_PLAYER_ID)
                .firstName(DEFAULT_FIRST_NAME)
                .lastName(DEFAULT_LAST_NAME)
                .marketValue(DEFAULT_MARKET_VALUE.intValue())
                .position(PlayerPosition.DEFENDER)
                .strength(DEFAULT_STRENGTH)
                .build();
    }

    public static PlayerResponseDto createPlayerWithoutTeam(Long id) {
        return createPlayerResponseDto(id).toBuilder()
                .team(null)
                .build();
    }

    public static PlayerResponseDto createPlayerAssignedToTeam(Long id, Long teamId) {
        return createPlayerResponseDto(id).toBuilder()
                .team(createTeamSimpleDto(teamId))
                .build();
    }

    public static CreateTeamRequestDto createSimpleCreateTeamRequestDto() {
        return createSimpleCreateTeamRequestDto(DEFAULT_LEAGUE_ID);
    }

    public static CreateTeamRequestDto createSimpleCreateTeamRequestDto(Long leagueId) {
        return CreateTeamRequestDto.builder()
                .name(DEFAULT_TEAM_NAME)
                .initialBudgetAmount(DEFAULT_BUDGET)
                .leagueId(leagueId)
                .build();
    }

    public static UpdateTeamRequestDto createUpdateTeamRequestDto(String name, BigDecimal budget) {
        return UpdateTeamRequestDto.builder()
                .name(name)
                .budget(budget)
                .build();
    }

    public static TransferPlayerRequestDto createTransferPlayerRequestDto() {
        return TransferPlayerRequestDto.builder()
                .fromTeamId(DEFAULT_TEAM_ID)
                .toTeamId(100L)
                .playerId(DEFAULT_PLAYER_ID)
                .build();
    }

    public static ManagerShortDto createDefaultManagerShortDto() {
        return ManagerShortDto.builder()
                .id(DEFAULT_MANAGER_ID)
                .firstName("Samuel")
                .lastName("Tuka")
                .build();
    }

    public static TeamWithLeagueAndManagerDto createTeamWithLeagueAndManagerDto() {
        return TeamWithLeagueAndManagerDto.builder()
                .team(createBaseTeamDto())
                .league(createDefaultLeagueDto())
                .manager(createDefaultManagerShortDto())
                .build();
    }

    public static TeamDetailResponseDto createTeamDetailDto() {
        return TeamDetailResponseDto.builder()
                .id(DEFAULT_TEAM_ID)
                .name(DEFAULT_TEAM_NAME)
                .budget(DEFAULT_BUDGET)
                .league(createDefaultLeagueDto())
                .manager(createDefaultManagerShortDto())
                .players(List.of(createDefaultPlayerShortDto()))
                .build();
    }

    public static BaseTeamDto createBaseTeamDto(Long id, String name, BigDecimal budget) {
        return BaseTeamDto.builder()
                .id(id)
                .name(name)
                .budget(budget)
                .build();
    }

    public static BaseTeamDto createBaseTeamDto() {
        return createBaseTeamDto(DEFAULT_TEAM_ID, DEFAULT_TEAM_NAME, DEFAULT_BUDGET);
    }

    public static BudgetResponseDto createBudgetResponseDto(Long budgetId, Long teamId, BigDecimal amount) {
        return BudgetResponseDto.builder()
                .budgetId(budgetId)
                .teamId(teamId)
                .amount(amount)
                .build();
    }

    public static BudgetResponseDto createBudgetResponseDto() {
        return createBudgetResponseDto(DEFAULT_BUDGET_ID, DEFAULT_TEAM_ID, DEFAULT_BUDGET);
    }

    public static UpsertLeagueRequestDto createUpsertLeagueRequestDto(String name, String country) {
        return UpsertLeagueRequestDto.builder()
                .name(name)
                .country(country)
                .build();
    }

    public static TeamPlayersStatsResponseDto createTeamPlayersStatsResponseDto(Long teamId) {
        return TeamPlayersStatsResponseDto.builder()
                .teamId(teamId)
                .players(List.of())
                .build();
    }

    public static EuropeChampionsLeagueDto createEuropeChampionsLeagueDto(Long id, String name, String country) {
        return EuropeChampionsLeagueDto.builder()
                .id(id)
                .name(name)
                .country(country)
                .build();
    }
}