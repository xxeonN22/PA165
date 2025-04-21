package cz.fi.muni.pa165.team.facade;

import cz.fi.muni.pa165.api.commonDto.ApiResponseDto;
import cz.fi.muni.pa165.api.financeService.BudgetResponseDto;
import cz.fi.muni.pa165.api.playerService.PlayerResponseDto;
import cz.fi.muni.pa165.api.teamService.*;
import cz.fi.muni.pa165.api.userService.UserResponseDto;
import cz.fi.muni.pa165.data.model.EuropeChampionsLeague;
import cz.fi.muni.pa165.data.model.Team;
import cz.fi.muni.pa165.team.api.dto.CreateTeamRequestDto;
import cz.fi.muni.pa165.team.api.dto.UpsertLeagueRequestDto;
import cz.fi.muni.pa165.team.api.dto.UpdateTeamRequestDto;
import cz.fi.muni.pa165.team.mappers.EuropeChampionsLeagueMapper;
import cz.fi.muni.pa165.team.mappers.ManagerMapper;
import cz.fi.muni.pa165.team.mappers.PlayerMapper;
import cz.fi.muni.pa165.team.mappers.TeamMapper;
import cz.fi.muni.pa165.team.service.FinanceServiceClient;
import cz.fi.muni.pa165.team.service.PlayerServiceClient;
import cz.fi.muni.pa165.team.service.TeamService;
import cz.fi.muni.pa165.team.service.UserServiceClient;
import cz.fi.muni.pa165.team.util.TestDataFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static cz.fi.muni.pa165.team.util.TestDataFactory.DEFAULT_TEAM_ID;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TeamFacadeImplTest {

    @InjectMocks
    private TeamFacadeImpl teamFacade;

    @Mock
    private TeamService teamService;

    @Mock
    private FinanceServiceClient financeService;

    @Mock
    private UserServiceClient userService;

    @Mock
    private PlayerServiceClient playerService;

    @Mock
    private TeamMapper teamMapper;

    @Mock
    ManagerMapper managerMapper;

    @Mock
    PlayerMapper playerMapper;

    @Mock
    private EuropeChampionsLeagueMapper leagueMapper;

    private Team team;
    private EuropeChampionsLeague league;
    private final Long teamId = DEFAULT_TEAM_ID;
    private final Long leagueId = TestDataFactory.DEFAULT_LEAGUE_ID;
    private final Long playerId = TestDataFactory.DEFAULT_PLAYER_ID;
    private final Long managerId = TestDataFactory.DEFAULT_MANAGER_ID;

    @BeforeEach
    void setUp() {
        team = TestDataFactory.createTeam("HC Košice");
        league = TestDataFactory.createLeague();
    }

    @Test
    void createTeam_shouldReturnBaseTeamDto() {
        team.setId(teamId);

        Long budgetId = TestDataFactory.DEFAULT_BUDGET_ID;
        CreateTeamRequestDto requestDto = TestDataFactory.createSimpleCreateTeamRequestDto();

        BaseTeamDto expectedDto = TestDataFactory.createBaseTeamDtoFromCreateRequest(requestDto);

        BudgetResponseDto budgetResponseDto = TestDataFactory.createBudgetResponseDto(budgetId,
                teamId, requestDto.getInitialBudgetAmount());

        when(financeService.getByTeamId(DEFAULT_TEAM_ID))
                .thenReturn(ApiResponseDto.ok("ok", budgetResponseDto));

        when(teamService.createTeam(any(Team.class), eq(requestDto.getLeagueId()), eq(requestDto.getInitialBudgetAmount())))
                .thenReturn(team);

        when(teamMapper.toDto(team)).thenReturn(TeamDto.builder().team(expectedDto).build());

        BaseTeamDto result = teamFacade.createTeam(requestDto);

        assertThat(result).usingRecursiveComparison().isEqualTo(expectedDto);

        verify(teamService).createTeam(any(Team.class), eq(requestDto.getLeagueId()), eq(requestDto.getInitialBudgetAmount()));
        verify(teamMapper).toDto(team);
    }

    @Test
    void updateTeam_shouldReturnUpdatedBaseTeamDto() {
        Long id = team.getId();
        UpdateTeamRequestDto dto = TestDataFactory.createUpdateTeamRequestDto("HC Košice Updated", BigDecimal.valueOf(2_200_000));
        BaseTeamDto baseTeamDto = TestDataFactory.createBaseTeamDto(id, dto.getName(), dto.getBudget());

        when(teamService.updateTeam(id, dto)).thenReturn(team);
        when(teamMapper.toBaseTeamDto(team)).thenReturn(baseTeamDto);

        BaseTeamDto result = teamFacade.updateTeam(id, dto);

        assertThat(result).isEqualTo(baseTeamDto);
        verify(teamService).updateTeam(id, dto);
        verify(teamMapper).toBaseTeamDto(team);
    }

    @Test
    void findById_shouldReturnTeamDetailDto() {
        team.setId(teamId);
        team.setManagerId(managerId);

        UserResponseDto userResponseDto = TestDataFactory.createUserResponseDto(managerId);
        PlayerResponseDto playerResponseDto = TestDataFactory.createPlayerResponseDto(TestDataFactory.DEFAULT_PLAYER_ID);

        ApiResponseDto<UserResponseDto> managerResponse = ApiResponseDto.ok("OK", userResponseDto);
        ApiResponseDto<List<PlayerResponseDto>> playersResponse = ApiResponseDto.ok("OK", List.of(playerResponseDto));

        TeamDetailResponseDto expected = TestDataFactory.createTeamDetailDto();
        ManagerShortDto managerShortDto = expected.getManager();
        PlayerShortDto playerShortDto = expected.getPlayers().get(0);

        when(teamService.findById(teamId)).thenReturn(team);
        when(userService.getUserById(managerId)).thenReturn(managerResponse);
        when(playerService.getPlayersByTeamId(teamId)).thenReturn(playersResponse);
        when(teamMapper.toTeamDetailDto(team)).thenReturn(expected);
        when(managerMapper.toShortDto(userResponseDto)).thenReturn(managerShortDto);
        when(playerMapper.toShortDto(playerResponseDto)).thenReturn(playerShortDto);

        TeamDetailResponseDto result = teamFacade.findById(teamId);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(expected.getId());
        assertThat(result.getManager()).isEqualTo(managerShortDto);
        assertThat(result.getPlayers()).containsExactly(playerShortDto);

        verify(teamService).findById(teamId);
        verify(userService).getUserById(managerId);
        verify(playerService).getPlayersByTeamId(teamId);
    }

    @Test
    void findAll_shouldReturnListOfTeams() {
        team.setId(TestDataFactory.DEFAULT_TEAM_ID);
        BudgetResponseDto budgetResponseDto = TestDataFactory.createBudgetResponseDto();
        List<Team> teams = List.of(team);
        TeamWithLeagueAndManagerDto dto = TestDataFactory.createTeamWithLeagueAndManagerDto();

        when(teamService.findAll()).thenReturn(teams);
        when(teamMapper.toTeamWithLeagueAndManagerDto(team)).thenReturn(dto);
        when(financeService.getByTeamId(anyLong())).thenReturn(ApiResponseDto.ok("OK", budgetResponseDto));

        List<TeamWithLeagueAndManagerDto> result = teamFacade.findAll();

        assertThat(result).containsExactly(dto);
        verify(teamService).findAll();
    }

    @Test
    void findByLeagueId_shouldReturnTeamsFromLeague() {
        team.setId(TestDataFactory.DEFAULT_TEAM_ID);
        BudgetResponseDto budgetResponseDto = TestDataFactory.createBudgetResponseDto();
        List<Team> teams = List.of(team);
        TeamWithLeagueAndManagerDto dto = TestDataFactory.createTeamWithLeagueAndManagerDto();

        when(teamService.findByLeagueId(leagueId)).thenReturn(teams);
        when(teamMapper.toTeamWithLeagueAndManagerDto(team)).thenReturn(dto);
        when(financeService.getByTeamId(anyLong())).thenReturn(ApiResponseDto.ok("OK", budgetResponseDto));

        List<TeamWithLeagueAndManagerDto> result = teamFacade.findByLeagueId(leagueId);

        assertThat(result).containsExactly(dto);
        verify(teamService).findByLeagueId(leagueId);
    }

    @Test
    void assignManager_shouldCallService() {
        teamFacade.assignManager(teamId, managerId);

        verify(teamService).assignManager(teamId, managerId);
    }

    @Test
    void removeManager_shouldCallService() {
        teamFacade.removeManager(teamId);

        verify(teamService).removeManager(teamId);
    }

    @Test
    void assignPlayer_shouldCallService() {
        teamFacade.assignPlayer(teamId, playerId);

        verify(teamService).assignPlayer(teamId, playerId);
    }

    @Test
    void removePlayer_shouldCallService() {
        teamFacade.removePlayer(teamId, playerId);

        verify(teamService).removePlayer(teamId, playerId);
    }

    @Test
    void transferPlayer_shouldCallService() {
        Long fromTeamId = DEFAULT_TEAM_ID;
        Long toTeamId = 100L;

        teamFacade.transferPlayer(fromTeamId, toTeamId, playerId);

        verify(teamService).transferPlayer(fromTeamId, toTeamId, playerId);
    }

    @Test
    void assignTeamToLeague_shouldCallService() {
        teamFacade.assignTeamToLeague(teamId, leagueId);

        verify(teamService).assignTeamToLeague(teamId, leagueId);
    }

    @Test
    void removeTeamFromLeague_shouldCallService() {
        teamFacade.removeTeamFromLeague(teamId);

        verify(teamService).removeTeamFromLeague(teamId);
    }

    @Test
    void deleteTeam_shouldCallService() {
        teamFacade.deleteTeam(teamId);

        verify(teamService).deleteTeam(teamId);
    }

    @Test
    void getPlayerIdsFromTeam_shouldReturnListOfUUIDs() {
        List<Long> expected = List.of(TestDataFactory.DEFAULT_PLAYER_ID);

        when(teamService.getPlayerIdsFromTeam(teamId)).thenReturn(expected);

        List<Long> result = teamFacade.getPlayerIdsFromTeam(teamId);

        assertThat(result).isEqualTo(expected);
        verify(teamService).getPlayerIdsFromTeam(teamId);
    }

    @Test
    void getTeamRosterWithStats_shouldReturnDto() {
        TeamPlayersStatsResponseDto expected = new TeamPlayersStatsResponseDto();

        when(teamService.getTeamRosterWithStats(teamId)).thenReturn(expected);

        TeamPlayersStatsResponseDto result = teamFacade.getTeamRosterWithStats(teamId);

        assertThat(result).isEqualTo(expected);
        verify(teamService).getTeamRosterWithStats(teamId);
    }

    @Test
    void findAvailableTeams_shouldReturnAvailableTeams() {
        team.setId(TestDataFactory.DEFAULT_TEAM_ID);
        BudgetResponseDto budgetResponseDto = TestDataFactory.createBudgetResponseDto();
        List<Team> teams = List.of(team);
        TeamWithLeagueAndManagerDto dto = TestDataFactory.createTeamWithLeagueAndManagerDto();

        when(teamService.findAvailableTeams()).thenReturn(teams);
        when(teamMapper.toTeamWithLeagueAndManagerDto(team)).thenReturn(dto);
        when(financeService.getByTeamId(anyLong())).thenReturn(ApiResponseDto.ok("OK", budgetResponseDto));

        List<TeamWithLeagueAndManagerDto> result = teamFacade.findAvailableTeams();

        assertThat(result).containsExactly(dto);
        verify(teamService).findAvailableTeams();
    }

    @Test
    void createLeague_shouldReturnDto() {
        UpsertLeagueRequestDto input = TestDataFactory.createUpsertLeagueRequestDto("Tipsport Extraliga", "Slovakia");
        LeagueWithoutTeamsDto expectedDto = TestDataFactory.createLeagueWithoutTeamsDto(league.getId(), league.getName(), league.getCountry());

        when(leagueMapper.toEntity(input)).thenReturn(league);
        when(teamService.createLeague(league)).thenReturn(league);
        when(leagueMapper.toShortDto(league)).thenReturn(expectedDto);

        LeagueWithoutTeamsDto result = teamFacade.createLeague(input);

        assertThat(result).isEqualTo(expectedDto);
        verify(teamService).createLeague(league);
    }

    @Test
    void updateLeague_shouldReturnUpdatedDto() {
        UpsertLeagueRequestDto input = new UpsertLeagueRequestDto("Updated League", "Czechia");

        EuropeChampionsLeague updated = TestDataFactory.createLeague();
        LeagueWithoutTeamsDto expectedDto = TestDataFactory.createLeagueWithoutTeamsDto(leagueId, updated.getName(), updated.getCountry());

        when(leagueMapper.toEntity(input)).thenReturn(updated);
        when(teamService.updateLeague(leagueId, updated)).thenReturn(updated);
        when(leagueMapper.toShortDto(updated)).thenReturn(expectedDto);

        LeagueWithoutTeamsDto result = teamFacade.updateLeague(leagueId, input);

        assertThat(result).isEqualTo(expectedDto);
        verify(teamService).updateLeague(leagueId, updated);
        verify(leagueMapper).toShortDto(updated);
    }

    @Test
    void findLeagueById_shouldReturnDto() {
        EuropeChampionsLeagueDto expectedDto = new EuropeChampionsLeagueDto();

        when(teamService.findLeagueById(leagueId)).thenReturn(league);
        when(leagueMapper.toDto(league)).thenReturn(expectedDto);

        EuropeChampionsLeagueDto result = teamFacade.findLeagueById(leagueId);

        assertThat(result).isEqualTo(expectedDto);
        verify(teamService).findLeagueById(leagueId);
    }

    @Test
    void findAllLeagues_shouldReturnListOfDtos() {
        LeagueWithoutTeamsDto dto = TestDataFactory.createLeagueWithoutTeamsDto(league.getId(), league.getName(), league.getCountry());

        when(teamService.findAllLeagues()).thenReturn(List.of(league));
        when(leagueMapper.toShortDto(league)).thenReturn(dto);

        List<LeagueWithoutTeamsDto> result = teamFacade.findAllLeagues();

        assertThat(result).containsExactly(dto);
        verify(teamService).findAllLeagues();
    }

    @Test
    void deleteLeague_shouldCallService() {
        teamFacade.deleteLeague(leagueId);

        verify(teamService).deleteLeague(leagueId);
    }

    @Test
    void findAll_shouldHandleTeamsWithoutManager() {
        Team teamWithoutManager = TestDataFactory.createTeam("Team Without Manager");
        BudgetResponseDto budgetResponseDto = TestDataFactory.createBudgetResponseDto();
        teamWithoutManager.setId(DEFAULT_TEAM_ID);
        teamWithoutManager.setManagerId(null);
        TeamWithLeagueAndManagerDto dto = TestDataFactory.createTeamWithLeagueAndManagerDto();

        when(teamService.findAll()).thenReturn(List.of(teamWithoutManager));
        when(teamMapper.toTeamWithLeagueAndManagerDto(teamWithoutManager)).thenReturn(dto);
        when(financeService.getByTeamId(anyLong())).thenReturn(ApiResponseDto.ok("OK", budgetResponseDto));

        List<TeamWithLeagueAndManagerDto> result = teamFacade.findAll();

        assertThat(result).hasSize(1);
        verify(teamService).findAll();
        verify(teamMapper).toTeamWithLeagueAndManagerDto(teamWithoutManager);
    }

    @Test
    void findByLeagueId_shouldHandleTeamsWithoutManager() {
        Team teamWithoutManager = TestDataFactory.createTeam("Team Without Manager");
        teamWithoutManager.setId(DEFAULT_TEAM_ID);
        teamWithoutManager.setManagerId(null);
        BudgetResponseDto budgetResponseDto = TestDataFactory.createBudgetResponseDto();
        TeamWithLeagueAndManagerDto dto = TestDataFactory.createTeamWithLeagueAndManagerDto();

        when(teamService.findByLeagueId(leagueId)).thenReturn(List.of(teamWithoutManager));
        when(teamMapper.toTeamWithLeagueAndManagerDto(teamWithoutManager)).thenReturn(dto);
        when(financeService.getByTeamId(anyLong())).thenReturn(ApiResponseDto.ok("OK", budgetResponseDto));

        List<TeamWithLeagueAndManagerDto> result = teamFacade.findByLeagueId(leagueId);

        assertThat(result).hasSize(1);
        verify(teamService).findByLeagueId(leagueId);
        verify(teamMapper).toTeamWithLeagueAndManagerDto(teamWithoutManager);
    }

    @Test
    void findByLeagueId_shouldMapManagerWhenPresent() {
        Team teamWithManager = TestDataFactory.createTeam("Team With Manager");
        teamWithManager.setId(DEFAULT_TEAM_ID);
        teamWithManager.setManagerId(managerId);
        BudgetResponseDto budgetResponseDto = TestDataFactory.createBudgetResponseDto();

        TeamWithLeagueAndManagerDto dto = TestDataFactory.createTeamWithLeagueAndManagerDto();
        UserResponseDto userResponseDto = TestDataFactory.createUserResponseDto(managerId);
        ManagerShortDto managerShortDto = TestDataFactory.createManagerShortDto();

        when(teamService.findByLeagueId(leagueId)).thenReturn(List.of(teamWithManager));
        when(teamMapper.toTeamWithLeagueAndManagerDto(teamWithManager)).thenReturn(dto);
        when(userService.getUserById(managerId)).thenReturn(ApiResponseDto.ok("OK", userResponseDto));
        when(managerMapper.toShortDto(userResponseDto)).thenReturn(managerShortDto);
        when(financeService.getByTeamId(anyLong())).thenReturn(ApiResponseDto.ok("OK", budgetResponseDto));

        List<TeamWithLeagueAndManagerDto> result = teamFacade.findByLeagueId(leagueId);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getManager()).isEqualTo(managerShortDto);

        verify(teamService).findByLeagueId(leagueId);
        verify(teamMapper).toTeamWithLeagueAndManagerDto(teamWithManager);
        verify(userService).getUserById(managerId);
        verify(managerMapper).toShortDto(userResponseDto);
    }

    @Test
    void findAll_shouldMapManagerWhenPresent() {
        Team teamWithManager = TestDataFactory.createTeam("Team With Manager");
        teamWithManager.setId(DEFAULT_TEAM_ID);
        teamWithManager.setManagerId(managerId);

        BudgetResponseDto budgetResponseDto = TestDataFactory.createBudgetResponseDto();
        TeamWithLeagueAndManagerDto dto = TestDataFactory.createTeamWithLeagueAndManagerDto();
        UserResponseDto userResponseDto = TestDataFactory.createUserResponseDto(managerId);
        ManagerShortDto managerShortDto = TestDataFactory.createManagerShortDto();

        when(teamService.findAll()).thenReturn(List.of(teamWithManager));
        when(teamMapper.toTeamWithLeagueAndManagerDto(teamWithManager)).thenReturn(dto);
        when(userService.getUserById(managerId)).thenReturn(ApiResponseDto.ok("OK", userResponseDto));
        when(managerMapper.toShortDto(userResponseDto)).thenReturn(managerShortDto);
        when(financeService.getByTeamId(anyLong())).thenReturn(ApiResponseDto.ok("OK", budgetResponseDto));

        List<TeamWithLeagueAndManagerDto> result = teamFacade.findAll();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getManager()).isEqualTo(managerShortDto);

        verify(teamService).findAll();
        verify(teamMapper).toTeamWithLeagueAndManagerDto(teamWithManager);
        verify(userService).getUserById(managerId);
        verify(managerMapper).toShortDto(userResponseDto);
    }
}