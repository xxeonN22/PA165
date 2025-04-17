package cz.fi.muni.pa165.team.service;

import cz.fi.muni.pa165.api.commonDto.ApiResponseDto;
import cz.fi.muni.pa165.api.financeService.BudgetRequestDto;
import cz.fi.muni.pa165.api.financeService.BudgetResponseDto;
import cz.fi.muni.pa165.api.financeService.UpdateBudgetRequestDto;
import cz.fi.muni.pa165.api.playerService.PlayerResponseDto;
import cz.fi.muni.pa165.api.teamService.TeamSimpleResponseDto;
import cz.fi.muni.pa165.api.userService.UserResponseDto;
import cz.fi.muni.pa165.data.enums.UserRole;
import cz.fi.muni.pa165.data.model.EuropeChampionsLeague;
import cz.fi.muni.pa165.data.model.Team;
import cz.fi.muni.pa165.exceptions.ConflictException;
import cz.fi.muni.pa165.exceptions.ResourceNotFoundException;
import cz.fi.muni.pa165.team.api.dto.AssignPlayerTeamRequestDto;
import cz.fi.muni.pa165.team.api.dto.UpdateTeamRequestDto;
import cz.fi.muni.pa165.team.data.repository.EuropeChampionsLeagueRepository;
import cz.fi.muni.pa165.team.data.repository.TeamRepository;
import cz.fi.muni.pa165.team.mappers.ManagerMapper;
import cz.fi.muni.pa165.team.mappers.PlayerMapper;
import cz.fi.muni.pa165.team.util.TestDataFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TeamServiceImplTest {

    @Mock
    private TeamRepository teamRepository;
    @Mock
    private EuropeChampionsLeagueRepository leagueRepository;
    @Mock
    private PlayerServiceClient playerService;
    @Mock
    private UserServiceClient userService;
    @Mock
    private FinanceServiceClient financeService;
    @Mock
    private ManagerMapper managerMapper;
    @Mock
    private PlayerMapper playerMapper;

    @InjectMocks
    private TeamServiceImpl teamService;

    private Team team;
    private EuropeChampionsLeague league;

    private final Long leagueId = TestDataFactory.DEFAULT_LEAGUE_ID;
    private final Long teamId = TestDataFactory.DEFAULT_TEAM_ID;
    private final Long playerId = TestDataFactory.DEFAULT_PLAYER_ID;
    private final Long managerId = TestDataFactory.DEFAULT_MANAGER_ID;
    private final Long nonExistentId = 100L;

    @BeforeEach
    void setUp() {
        team = TestDataFactory.createTeam(TestDataFactory.DEFAULT_TEAM_NAME);
        league = TestDataFactory.createLeague();
    }

    @Test
    void createTeam_shouldCreateSuccessfully() {
        league.setId(leagueId);

        BigDecimal budgetAmount = TestDataFactory.DEFAULT_BUDGET;

        Long budgetId = TestDataFactory.DEFAULT_BUDGET_ID;
        BudgetResponseDto budgetResponse = TestDataFactory.createBudgetResponseDto(budgetId, teamId, budgetAmount);

        ApiResponseDto<BudgetResponseDto> responseDto = ApiResponseDto.ok("Created", budgetResponse);

        when(leagueRepository.findById(leagueId)).thenReturn(Optional.of(league));
        when(teamRepository.findAll()).thenReturn(List.of());
        when(teamRepository.save(any(Team.class))).thenAnswer(invocation -> {
            Team saved = invocation.getArgument(0);
            saved.setId(TestDataFactory.DEFAULT_TEAM_ID);
            return saved;
        });
        when(financeService.create(any(BudgetRequestDto.class))).thenReturn(responseDto);

        Team result = teamService.createTeam(team, leagueId, budgetAmount);

        assertThat(result.getId()).isEqualTo(teamId);
        assertThat(result.getBudgetId()).isEqualTo(budgetId);

        verify(financeService).create(any(BudgetRequestDto.class));
        verify(teamRepository, times(2)).save(any(Team.class));
    }

    @Test
    void createTeam_shouldThrowConflict_whenNameAlreadyExistsInLeague() {
        league.setId(leagueId);
        team.setLeague(league);

        Team duplicate = team.toBuilder().build();
        duplicate.setLeague(league);

        when(leagueRepository.findById(leagueId)).thenReturn(Optional.of(league));
        when(teamRepository.findAll()).thenReturn(List.of(team));

        assertThatThrownBy(() -> teamService.createTeam(duplicate, leagueId, TestDataFactory.DEFAULT_BUDGET))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("already exists in this league");
    }

    @Test
    void updateTeam_shouldUpdateSuccessfully() {
        Long budgetId = TestDataFactory.DEFAULT_BUDGET_ID;

        team.setId(teamId);
        team.setBudgetId(budgetId);

        BigDecimal updatedAmount = TestDataFactory.DEFAULT_BUDGET;

        UpdateTeamRequestDto dto = TestDataFactory.createUpdateTeamRequestDto("New Name", updatedAmount);

        when(teamRepository.findById(teamId)).thenReturn(Optional.of(team));
        when(teamRepository.findAll()).thenReturn(List.of(team));

        when(financeService.update(eq(budgetId), any(UpdateBudgetRequestDto.class)))
                .thenReturn(ApiResponseDto.ok("Updated", TestDataFactory.createBudgetResponseDto(budgetId, teamId, updatedAmount)));

        Team result = teamService.updateTeam(teamId, dto);

        assertThat(result.getName()).isEqualTo("New Name");
        verify(financeService).update(eq(budgetId), any(UpdateBudgetRequestDto.class));
        verify(teamRepository).save(result);
    }

    @Test
    void updateTeam_shouldThrowConflict_whenNameAlreadyUsedInLeague() {
        team.setId(teamId);

        league.setId(TestDataFactory.DEFAULT_LEAGUE_ID);
        team.setLeague(league);

        Team otherTeam = TestDataFactory.createTeam("New Name");
        otherTeam.setId(2L);
        otherTeam.setLeague(league);

        when(teamRepository.findById(teamId)).thenReturn(Optional.of(team));
        when(teamRepository.findAll()).thenReturn(List.of(team, otherTeam));

        UpdateTeamRequestDto updateDto = TestDataFactory.createUpdateTeamRequestDto("New Name", TestDataFactory.DEFAULT_BUDGET);

        assertThatThrownBy(() -> teamService.updateTeam(teamId, updateDto))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("already exists in this league");
    }

    @Test
    void findById_shouldReturnTeam_whenExists() {
        when(teamRepository.findById(team.getId())).thenReturn(Optional.of(team));

        Team result = teamService.findById(team.getId());

        assertThat(result).isEqualTo(team);
    }

    @Test
    void findById_shouldThrowException_whenNotFound() {
        when(teamRepository.findById(nonExistentId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> teamService.findById(nonExistentId)).isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("not found");
    }

    @Test
    void findAll_shouldReturnAllTeams() {
        when(teamRepository.findAll()).thenReturn(List.of(team));

        List<Team> result = teamService.findAll();

        assertThat(result).containsExactly(team);
    }

    @Test
    void findAvailableTeams_shouldReturnOnlyTeamsWithoutManager() {
        team.setManagerId(managerId);

        Team withoutManager = team.toBuilder()
                .id(100L)
                .name("HC Poprad")
                .managerId(null)
                .build();

        when(teamRepository.findAll()).thenReturn(List.of(team, withoutManager));

        List<Team> available = teamService.findAvailableTeams();

        assertThat(available).containsExactly(withoutManager);
    }

    @Test
    void findByLeagueId_shouldReturnTeamsInLeague() {
        league.setId(teamId);
        team.setLeague(league);

        when(teamRepository.findAll()).thenReturn(List.of(team));

        List<Team> result = teamService.findByLeagueId(team.getLeague().getId());

        assertThat(result).containsExactly(team);
    }

    @Test
    void assignManager_shouldSucceed() {
        when(teamRepository.findById(team.getId())).thenReturn(Optional.of(team));

        UserResponseDto userDto = new UserResponseDto();
        userDto.setId(managerId);
        userDto.setRole(UserRole.valueOf("MANAGER"));

        when(userService.getUserById(userDto.getId()))
                .thenReturn(ApiResponseDto.ok("User found", userDto));
        when(managerMapper.toEntity(userDto)).thenReturn(TestDataFactory.createManager());

        team.setManagerId(null);
        teamService.assignManager(team.getId(), userDto.getId());

        verify(teamRepository).save(any(Team.class));
    }

    @Test
    void assignManager_shouldThrow_whenTeamAlreadyHasManager() {
        team.setManagerId(managerId);
        team.setLeague(league);

        when(teamRepository.findById(team.getId())).thenReturn(Optional.of(team));

        assertThatThrownBy(() -> teamService.assignManager(team.getId(), managerId))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("already has a manager");
    }

    @Test
    void assignManager_shouldThrow_whenUserNotManagerRole() {
        team.setManagerId(null);

        when(teamRepository.findById(team.getId())).thenReturn(Optional.of(team));

        UserResponseDto userDto = new UserResponseDto();
        userDto.setId(100L);
        userDto.setRole(UserRole.valueOf("ADMIN"));

        when(userService.getUserById(userDto.getId()))
                .thenReturn(ApiResponseDto.ok("User found", userDto));

        assertThatThrownBy(() -> teamService.assignManager(team.getId(), userDto.getId()))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("not a manager");
    }

    @Test
    void assignManager_shouldThrow_whenManagerAlreadyAssigned() {
        team.setId(teamId);
        team.setManagerId(managerId);

        when(teamRepository.findById(teamId)).thenReturn(Optional.of(team));

        assertThatThrownBy(() -> teamService.assignManager(teamId, managerId)).isInstanceOf(ConflictException.class)
                .hasMessageContaining("Team already has a manager.");
    }

    @Test
    void removeManager_shouldSucceed() {
        team.setManagerId(TestDataFactory.createManager().getId());

        when(teamRepository.findById(team.getId())).thenReturn(Optional.of(team));

        teamService.removeManager(team.getId());

        verify(teamRepository).save(team);
        assertThat(team.getManagerId()).isNull();
    }

    @Test
    void assignPlayer_shouldSucceed() {
        when(teamRepository.findById(teamId)).thenReturn(Optional.of(team));

        PlayerResponseDto player = new PlayerResponseDto();
        player.setId(playerId);
        player.setTeam(null);

        when(playerService.getPlayerById(playerId)).thenReturn(ApiResponseDto.ok("Player", player));

        AssignPlayerTeamRequestDto updateDto = new AssignPlayerTeamRequestDto();

        when(playerMapper.toRequestDto(player)).thenReturn(updateDto);

        teamService.assignPlayer(teamId, playerId);

        verify(playerService).updatePlayer(eq(playerId), any());
    }

    @Test
    void removePlayer_shouldSucceed() {
        when(teamRepository.findById(teamId)).thenReturn(Optional.of(team));

        PlayerResponseDto player = new PlayerResponseDto();
        player.setId(playerId);

        TeamSimpleResponseDto teamDto = new TeamSimpleResponseDto();
        teamDto.setId(teamId);

        player.setTeam(teamDto);

        when(playerService.getPlayerById(playerId)).thenReturn(ApiResponseDto.ok("Player", player));
        when(playerMapper.toRequestDto(player)).thenReturn(new AssignPlayerTeamRequestDto());

        teamService.removePlayer(teamId, playerId);

        verify(playerService).updatePlayer(eq(playerId), any());
    }

    @Test
    void transferPlayer_shouldThrow_whenSameTeam() {
        assertThatThrownBy(() -> teamService.transferPlayer(teamId, teamId, playerId))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("same team");
    }

    @Test
    void transferPlayer_shouldThrow_whenPlayerNotAssignedAnywhere() {
        Long toId = 100L;

        team.setId(teamId);

        when(teamRepository.findById(teamId)).thenReturn(Optional.of(team));
        when(teamRepository.findById(toId)).thenReturn(Optional.of(team.toBuilder().id(toId).build()));

        PlayerResponseDto dto = new PlayerResponseDto();
        dto.setId(playerId);
        dto.setTeam(null);

        when(playerService.getPlayerById(playerId)).thenReturn(ApiResponseDto.ok("Player", dto));

        assertThatThrownBy(() -> teamService.transferPlayer(teamId, toId, playerId))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("not assigned");
    }

    @Test
    void transferPlayer_shouldThrow_whenPlayerNotAssignedToFromTeam() {
        Long toId = 100L;

        when(teamRepository.findById(teamId)).thenReturn(Optional.of(team.toBuilder().id(teamId).build()));
        when(teamRepository.findById(toId)).thenReturn(Optional.of(team.toBuilder().id(toId).build()));

        TeamSimpleResponseDto differentTeam = new TeamSimpleResponseDto();
        differentTeam.setId(toId);

        PlayerResponseDto dto = PlayerResponseDto.builder()
                .id(playerId)
                .team(differentTeam)
                .marketValue(BigDecimal.TEN)
                .build();

        when(playerService.getPlayerById(playerId)).thenReturn(ApiResponseDto.ok("Player", dto));

        assertThatThrownBy(() -> teamService.transferPlayer(teamId, toId, playerId))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("not assigned to the specified source team");
    }

    @Test
    void assignTeamToLeague_shouldSucceed() {
        when(teamRepository.findById(team.getId())).thenReturn(Optional.of(team));
        when(leagueRepository.findById(leagueId)).thenReturn(Optional.of(league));

        teamService.assignTeamToLeague(team.getId(), leagueId);

        assertThat(team.getLeague()).isEqualTo(league);

        verify(teamRepository).save(team);
    }

    @Test
    void removeTeamFromLeague_shouldSucceed() {
        team.setLeague(league);

        when(teamRepository.findById(team.getId())).thenReturn(Optional.of(team));

        teamService.removeTeamFromLeague(team.getId());

        assertThat(team.getLeague()).isNull();
        verify(teamRepository).save(team);
    }

    @Test
    void removeTeamFromLeague_shouldThrow_whenTeamNotInLeague() {
        team.setLeague(null);

        when(teamRepository.findById(team.getId())).thenReturn(Optional.of(team));

        assertThatThrownBy(() -> teamService.removeTeamFromLeague(team.getId()))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("not assigned to any league");
    }

    @Test
    void createLeague_shouldSucceed() {
        league.setId(leagueId);

        EuropeChampionsLeague leagueToCreate = league.toBuilder().build();
        when(leagueRepository.findAll()).thenReturn(List.of());

        EuropeChampionsLeague result = teamService.createLeague(leagueToCreate);

        assertThat(result.getId()).isNotNull();

        verify(leagueRepository).save(any());
    }

    @Test
    void createLeague_shouldThrow_whenNameExists() {
        when(leagueRepository.findAll()).thenReturn(List.of(league));

        EuropeChampionsLeague duplicate = league.toBuilder().id(null).build();

        assertThatThrownBy(() -> teamService.createLeague(duplicate))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("already exists");
    }

    @Test
    void updateLeague_shouldSucceed() {
        league.setId(leagueId);

        when(leagueRepository.findById(leagueId)).thenReturn(Optional.of(league));
        when(leagueRepository.findAll()).thenReturn(List.of(league));

        EuropeChampionsLeague updated = league.toBuilder().name("New League").country("Germany").build();
        EuropeChampionsLeague result = teamService.updateLeague(leagueId, updated);

        assertThat(result.getName()).isEqualTo("New League");
        assertThat(result.getCountry()).isEqualTo("Germany");

        verify(leagueRepository).save(result);
    }

    @Test
    void updateLeague_shouldThrow_whenNameConflict() {
        league.setId(leagueId);

        EuropeChampionsLeague other = league.toBuilder().id(100L).name("New League").build();

        when(leagueRepository.findById(leagueId)).thenReturn(Optional.of(league));
        when(leagueRepository.findAll()).thenReturn(List.of(league, other));

        EuropeChampionsLeague attempt = league.toBuilder().id(100L).name("New League").build();

        assertThatThrownBy(() -> teamService.updateLeague(leagueId, attempt))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("already exists");
    }

    @Test
    void deleteLeague_shouldSoftDeleteAndUnlinkFromTeams() {
        league.setId(leagueId);

        Team teamInLeague = team.toBuilder().league(league).build();

        when(leagueRepository.findById(leagueId)).thenReturn(Optional.of(league));
        when(teamRepository.findAll()).thenReturn(List.of(teamInLeague));

        teamService.deleteLeague(leagueId);

        verify(leagueRepository, never()).deleteById(any());

        verify(leagueRepository).save(argThat(savedLeague ->
                savedLeague.getDeletedAt() != null &&
                        savedLeague.getId().equals(leagueId)
        ));

        verify(teamRepository).save(argThat(updatedTeam -> updatedTeam.getLeague() == null));
    }

    @Test
    void deleteLeague_shouldThrow_whenNotFound() {
        when(leagueRepository.findById(nonExistentId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> teamService.deleteLeague(nonExistentId)).isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("not found");
    }

    @Test
    void findLeagueById_shouldReturnLeague() {
        when(leagueRepository.findById(league.getId())).thenReturn(Optional.of(league));

        EuropeChampionsLeague result = teamService.findLeagueById(league.getId());

        assertThat(result).isEqualTo(league);
    }

    @Test
    void findLeagueById_shouldThrow_whenNotFound() {
        when(leagueRepository.findById(nonExistentId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> teamService.findLeagueById(nonExistentId)).isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("not found");
    }

    @Test
    void findAllLeagues_shouldReturnAll() {
        when(leagueRepository.findAll()).thenReturn(List.of(league));

        List<EuropeChampionsLeague> result = teamService.findAllLeagues();

        assertThat(result).containsExactly(league);
    }
}
