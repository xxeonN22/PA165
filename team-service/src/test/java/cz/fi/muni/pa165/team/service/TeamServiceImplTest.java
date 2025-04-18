package cz.fi.muni.pa165.team.service;

import cz.fi.muni.pa165.api.commonDto.ApiResponseDto;
import cz.fi.muni.pa165.api.financeService.BudgetRequestDto;
import cz.fi.muni.pa165.api.financeService.BudgetResponseDto;
import cz.fi.muni.pa165.api.financeService.UpdateBudgetRequestDto;
import cz.fi.muni.pa165.api.playerService.PlayerResponseDto;
import cz.fi.muni.pa165.api.playerService.PlayerWithStatsOnlyResponseDto;
import cz.fi.muni.pa165.api.teamService.TeamPlayersStatsResponseDto;
import cz.fi.muni.pa165.api.teamService.TeamSimpleResponseDto;
import cz.fi.muni.pa165.api.userService.UserResponseDto;
import cz.fi.muni.pa165.data.enums.UserRole;
import cz.fi.muni.pa165.data.model.EuropeChampionsLeague;
import cz.fi.muni.pa165.data.model.Manager;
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
import java.time.Instant;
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

    @Test
    void findAllLeagues_shouldNotReturnDeletedLeagues() {
        EuropeChampionsLeague activeLeague = TestDataFactory.createLeague();
        activeLeague.setId(1L);

        EuropeChampionsLeague deletedLeague = TestDataFactory.createLeague();
        deletedLeague.setId(2L);
        deletedLeague.setName("Deleted League");
        deletedLeague.setCountry("Czechia");
        deletedLeague.setDeletedAt(Instant.now());

        when(leagueRepository.findAll()).thenReturn(List.of(activeLeague, deletedLeague));

        List<EuropeChampionsLeague> result = teamService.findAllLeagues();

        assertThat(result).containsExactly(activeLeague);
        assertThat(result).doesNotContain(deletedLeague);
    }

    @Test
    void findLeagueById_shouldThrow_whenLeagueIsDeleted() {
        EuropeChampionsLeague deletedLeague = TestDataFactory.createLeague();
        deletedLeague.setId(TestDataFactory.DEFAULT_LEAGUE_ID);
        deletedLeague.setDeletedAt(Instant.now());

        when(leagueRepository.findById(deletedLeague.getId())).thenReturn(Optional.of(deletedLeague));

        assertThatThrownBy(() -> teamService.findLeagueById(deletedLeague.getId()))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("not found");
    }

    @Test
    void deleteLeague_shouldNotUnlinkTeamsFromOtherLeagues() {
        EuropeChampionsLeague targetLeague = TestDataFactory.createLeague();
        targetLeague.setId(TestDataFactory.DEFAULT_LEAGUE_ID);

        EuropeChampionsLeague otherLeague = TestDataFactory.createOtherLeague();

        Team teamInOtherLeague = TestDataFactory.createTeam("Other Team");
        teamInOtherLeague.setLeague(otherLeague);

        when(leagueRepository.findById(targetLeague.getId())).thenReturn(Optional.of(targetLeague));
        when(teamRepository.findAll()).thenReturn(List.of(teamInOtherLeague));

        teamService.deleteLeague(targetLeague.getId());

        verify(teamRepository, never()).save(argThat(t -> t.getLeague() == null && t.getId().equals(teamInOtherLeague.getId())));
        verify(leagueRepository).save(argThat(savedLeague -> savedLeague.getDeletedAt() != null));
    }

    @Test
    void createLeague_shouldAllowSameNameIfOldLeagueDeleted() {
        EuropeChampionsLeague deletedLeague = TestDataFactory.createLeague();
        deletedLeague.setId(TestDataFactory.DEFAULT_LEAGUE_ID);
        deletedLeague.setDeletedAt(Instant.now());

        when(leagueRepository.findAll()).thenReturn(List.of(deletedLeague));

        EuropeChampionsLeague toCreate = TestDataFactory.createLeague();
        toCreate.setId(null);

        EuropeChampionsLeague result = teamService.createLeague(toCreate);

        assertThat(result).isNotNull();
        verify(leagueRepository).save(any(EuropeChampionsLeague.class));
    }

    @Test
    void getTeamRosterWithStats_shouldReturnPlayerStats() {
        when(teamRepository.findById(teamId)).thenReturn(Optional.of(team));

        PlayerResponseDto player1 = TestDataFactory.createPlayerResponseDto(1L);
        player1.setStrength(80);

        PlayerResponseDto player2 = TestDataFactory.createPlayerResponseDto(2L);
        player2.setStrength(90);

        when(playerService.getPlayersByTeamId(teamId))
                .thenReturn(ApiResponseDto.ok("Players", List.of(player1, player2)));

        TeamPlayersStatsResponseDto result = teamService.getTeamRosterWithStats(teamId);

        assertThat(result).isNotNull();
        assertThat(result.getTeamId()).isEqualTo(teamId);
        assertThat(result.getPlayers()).hasSize(2);

        PlayerWithStatsOnlyResponseDto firstPlayer = result.getPlayers().get(0);
        assertThat(firstPlayer.getId()).isEqualTo(1L);
        assertThat(firstPlayer.getStrength()).isEqualTo(80);

        PlayerWithStatsOnlyResponseDto secondPlayer = result.getPlayers().get(1);
        assertThat(secondPlayer.getId()).isEqualTo(2L);
        assertThat(secondPlayer.getStrength()).isEqualTo(90);

        verify(teamRepository).findById(teamId);
        verify(playerService).getPlayersByTeamId(teamId);
    }

    @Test
    void getPlayerIdsFromTeam_shouldReturnListOfPlayerIds() {
        when(teamRepository.findById(teamId)).thenReturn(Optional.of(team));

        PlayerResponseDto player1 = TestDataFactory.createPlayerResponseDto(1L);
        PlayerResponseDto player2 = TestDataFactory.createPlayerResponseDto(2L);

        when(playerService.getPlayersByTeamId(teamId))
                .thenReturn(ApiResponseDto.ok("Players", List.of(player1, player2)));

        List<Long> result = teamService.getPlayerIdsFromTeam(teamId);

        assertThat(result).containsExactly(1L, 2L);

        verify(teamRepository).findById(teamId);
        verify(playerService).getPlayersByTeamId(teamId);
    }

    @Test
    void assignTeamToLeague_shouldThrow_whenAlreadyAssigned() {
        EuropeChampionsLeague existingLeague = TestDataFactory.createLeague();
        existingLeague.setId(leagueId);

        team.setLeague(existingLeague);

        when(teamRepository.findById(team.getId())).thenReturn(Optional.of(team));
        when(leagueRepository.findById(leagueId)).thenReturn(Optional.of(existingLeague));

        assertThatThrownBy(() -> teamService.assignTeamToLeague(team.getId(), leagueId))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("already assigned to this league");

        verify(teamRepository, never()).save(any());
    }

    @Test
    void assignTeamToLeague_shouldThrow_whenLeagueNotFound() {
        when(teamRepository.findById(team.getId())).thenReturn(Optional.of(team));
        when(leagueRepository.findById(leagueId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> teamService.assignTeamToLeague(team.getId(), leagueId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("not found");

        verify(teamRepository, never()).save(any());
    }

    @Test
    void transferPlayer_shouldThrow_whenPlayerTeamIdIsNull() {
        Long toId = 100L;

        when(teamRepository.findById(teamId)).thenReturn(Optional.of(team));
        when(teamRepository.findById(toId)).thenReturn(Optional.of(team.toBuilder().id(toId).build()));

        PlayerResponseDto player = TestDataFactory.createPlayerResponseDto(playerId);
        player.setTeam(new TeamSimpleResponseDto()); // id null intentionally

        when(playerService.getPlayerById(playerId)).thenReturn(ApiResponseDto.ok("Player", player));

        assertThatThrownBy(() -> teamService.transferPlayer(teamId, toId, playerId))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("not assigned to any team");
    }

    @Test
    void transferPlayer_shouldSucceed_whenPlayerCorrectlyAssigned() {
        Long toId = 100L;
        BigDecimal marketValue = BigDecimal.valueOf(1_000_000);

        Team fromTeam = team.toBuilder().id(teamId).build();
        Team toTeam = team.toBuilder().id(toId).build();

        when(teamRepository.findById(teamId)).thenReturn(Optional.of(fromTeam));
        when(teamRepository.findById(toId)).thenReturn(Optional.of(toTeam));

        PlayerResponseDto player = TestDataFactory.createPlayerResponseDto(playerId);
        TeamSimpleResponseDto teamDto = new TeamSimpleResponseDto();
        teamDto.setId(teamId);
        player.setTeam(teamDto);
        player.setMarketValue(marketValue);

        when(playerService.getPlayerById(playerId)).thenReturn(ApiResponseDto.ok("Player", player));
        when(playerMapper.toRequestDto(any(PlayerResponseDto.class)))
                .thenReturn(new AssignPlayerTeamRequestDto());

        teamService.transferPlayer(teamId, toId, playerId);

        verify(financeService).transfer(argThat(dto ->
                dto.getFromTeamId().equals(teamId) &&
                        dto.getToTeamId().equals(toId) &&
                        dto.getAmount().equals(marketValue)
        ));
        verify(playerService, times(2)).updatePlayer(eq(playerId), any());
    }

    @Test
    void removePlayer_shouldThrow_whenPlayerHasNoTeam() {
        when(teamRepository.findById(teamId)).thenReturn(Optional.of(team));

        PlayerResponseDto player = TestDataFactory.createPlayerResponseDto(playerId);
        player.setTeam(null);

        when(playerService.getPlayerById(playerId)).thenReturn(ApiResponseDto.ok("Player", player));

        assertThatThrownBy(() -> teamService.removePlayer(teamId, playerId))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("Player is not part of the team.");
    }

    @Test
    void removePlayer_shouldThrow_whenPlayerAssignedToDifferentTeam() {
        when(teamRepository.findById(teamId)).thenReturn(Optional.of(team));

        PlayerResponseDto player = TestDataFactory.createPlayerResponseDto(playerId);
        TeamSimpleResponseDto wrongTeam = new TeamSimpleResponseDto();
        wrongTeam.setId(999L);
        player.setTeam(wrongTeam);

        when(playerService.getPlayerById(playerId)).thenReturn(ApiResponseDto.ok("Player", player));

        assertThatThrownBy(() -> teamService.removePlayer(teamId, playerId))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("Player is not part of the team.");
    }

    @Test
    void assignPlayer_shouldThrow_whenPlayerAlreadyAssignedToSameTeam() {
        when(teamRepository.findById(teamId)).thenReturn(Optional.of(team));

        PlayerResponseDto player = TestDataFactory.createPlayerResponseDto(playerId);
        TeamSimpleResponseDto teamDto = new TeamSimpleResponseDto();
        teamDto.setId(teamId);
        player.setTeam(teamDto);

        when(playerService.getPlayerById(playerId))
                .thenReturn(ApiResponseDto.ok("Player", player));

        assertThatThrownBy(() -> teamService.assignPlayer(teamId, playerId))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("already assigned to this team");
    }

    @Test
    void removeManager_shouldSucceed_whenManagerAssigned() {
        team.setManagerId(managerId);

        when(teamRepository.findById(teamId)).thenReturn(Optional.of(team));

        teamService.removeManager(teamId);

        assertThat(team.getManagerId()).isNull();
        verify(teamRepository).save(team);
    }

    @Test
    void assignManager_shouldThrow_whenManagerAlreadyAssignedToTeam() {
        team.setManagerId(null);

        when(teamRepository.findById(teamId)).thenReturn(Optional.of(team));

        UserResponseDto userDto = TestDataFactory.createUserResponseDto(managerId);

        when(userService.getUserById(managerId)).thenReturn(ApiResponseDto.ok("Found", userDto));

        Manager manager = TestDataFactory.createManager();
        manager.setId(managerId);
        manager.setTeamId(999L);

        when(managerMapper.toEntity(userDto)).thenReturn(manager);

        assertThatThrownBy(() -> teamService.assignManager(teamId, managerId))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("Manager is already assigned to another team");

        verify(managerMapper).toEntity(userDto);
    }

    @Test
    void findByLeagueId_shouldExcludeTeamsWithoutLeagueOrWithDifferentLeague() {
        Team correctTeam = TestDataFactory.createTeam("Correct Team").toBuilder()
                .league(EuropeChampionsLeague.builder().id(leagueId).build())
                .deletedAt(null)
                .build();

        Team noLeagueTeam = TestDataFactory.createTeam("No League Team").toBuilder()
                .id(2L)
                .league(null)
                .deletedAt(null)
                .build();

        Team differentLeagueTeam = TestDataFactory.createTeam("Different League Team").toBuilder()
                .id(3L)
                .league(EuropeChampionsLeague.builder().id(999L).build())
                .deletedAt(null)
                .build();

        when(teamRepository.findAll()).thenReturn(List.of(correctTeam, noLeagueTeam, differentLeagueTeam));

        List<Team> result = teamService.findByLeagueId(leagueId);

        assertThat(result).containsExactly(correctTeam);
    }

    @Test
    void findAvailableTeams_shouldExcludeDeletedTeams() {
        Team activeTeam = TestDataFactory.createAvailableTeam();

        Team deletedTeam = TestDataFactory.createDeletedTeam();

        when(teamRepository.findAll()).thenReturn(List.of(activeTeam, deletedTeam));

        List<Team> result = teamService.findAvailableTeams();

        assertThat(result).containsExactly(activeTeam);
    }

    @Test
    void findByLeagueId_shouldNotReturnDeletedTeams() {
        EuropeChampionsLeague league = TestDataFactory.createLeague();
        league.setId(leagueId);

        Team activeTeam = TestDataFactory.createTeam("Active Team");
        activeTeam.setLeague(league);
        activeTeam.setDeletedAt(null);

        Team deletedTeam = TestDataFactory.createTeam("Deleted Team");
        deletedTeam.setLeague(league);
        deletedTeam.setDeletedAt(Instant.now());

        when(teamRepository.findAll()).thenReturn(List.of(activeTeam, deletedTeam));

        List<Team> result = teamService.findByLeagueId(leagueId);

        assertThat(result).containsExactly(activeTeam);
        assertThat(result).doesNotContain(deletedTeam);
    }

    @Test
    void findAll_shouldNotReturnDeletedTeams() {
        Team activeTeam = TestDataFactory.createTeam("Active Team").toBuilder()
                .deletedAt(null)
                .build();

        Team deletedTeam = TestDataFactory.createTeam("Deleted Team").toBuilder()
                .deletedAt(Instant.now())
                .build();

        when(teamRepository.findAll()).thenReturn(List.of(activeTeam, deletedTeam));

        List<Team> result = teamService.findAll();

        assertThat(result).containsExactly(activeTeam);
    }

    @Test
    void findById_shouldThrow_whenTeamIsDeleted() {
        Team deletedTeam = TestDataFactory.createTeam("Deleted Team").toBuilder()
                .id(teamId)
                .deletedAt(Instant.now())
                .build();

        when(teamRepository.findById(teamId)).thenReturn(Optional.of(deletedTeam));

        assertThatThrownBy(() -> teamService.findById(teamId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("not found");
    }

    @Test
    void updateTeam_shouldSkipBudgetUpdate_whenBudgetIsNull() {
        UpdateTeamRequestDto dto = TestDataFactory.createUpdateTeamRequestDto("New Name", null);

        Team existingTeam = TestDataFactory.createTeam("Existing Team");
        existingTeam.setId(teamId);

        when(teamRepository.findById(teamId)).thenReturn(Optional.of(existingTeam));
        when(teamRepository.findAll()).thenReturn(List.of(existingTeam));

        Team updated = teamService.updateTeam(teamId, dto);

        assertThat(updated.getName()).isEqualTo("New Name");
        verify(financeService, never()).update(any(), any());
        verify(teamRepository).save(updated);
    }

    @Test
    void updateTeam_shouldSucceed_whenTeamHasNoLeague() {
        UpdateTeamRequestDto dto = TestDataFactory.createUpdateTeamRequestDto("New Name", TestDataFactory.DEFAULT_BUDGET);

        Team teamWithoutLeague = TestDataFactory.createTeam("Team Without League");
        teamWithoutLeague.setId(teamId);
        teamWithoutLeague.setLeague(null);
        teamWithoutLeague.setBudgetId(TestDataFactory.DEFAULT_BUDGET_ID);

        when(teamRepository.findById(teamId)).thenReturn(Optional.of(teamWithoutLeague));
        when(teamRepository.findAll()).thenReturn(List.of(teamWithoutLeague));

        when(financeService.update(eq(TestDataFactory.DEFAULT_BUDGET_ID), any(UpdateBudgetRequestDto.class)))
                .thenReturn(ApiResponseDto.ok("Updated", TestDataFactory.createBudgetResponseDto(TestDataFactory.DEFAULT_BUDGET_ID, teamId, TestDataFactory.DEFAULT_BUDGET)));

        Team updated = teamService.updateTeam(teamId, dto);

        assertThat(updated.getName()).isEqualTo("New Name");
        verify(financeService).update(eq(TestDataFactory.DEFAULT_BUDGET_ID), any(UpdateBudgetRequestDto.class));
        verify(teamRepository).save(updated);
    }

    @Test
    void updateTeam_shouldSucceed_whenTeamNameIsDifferent() {
        UpdateTeamRequestDto dto = TestDataFactory.createUpdateTeamRequestDto("Completely Different Name", TestDataFactory.DEFAULT_BUDGET);

        Team existingTeam = TestDataFactory.createTeam("Existing Team");
        existingTeam.setId(teamId);
        existingTeam.setBudgetId(TestDataFactory.DEFAULT_BUDGET_ID);

        Team anotherTeam = TestDataFactory.createTeam("Another Team");
        anotherTeam.setId(999L);
        anotherTeam.setLeague(TestDataFactory.createLeague());

        when(teamRepository.findById(teamId)).thenReturn(Optional.of(existingTeam));
        when(teamRepository.findAll()).thenReturn(List.of(existingTeam, anotherTeam));

        when(financeService.update(eq(TestDataFactory.DEFAULT_BUDGET_ID), any(UpdateBudgetRequestDto.class)))
                .thenReturn(ApiResponseDto.ok("Updated", TestDataFactory.createBudgetResponseDto(TestDataFactory.DEFAULT_BUDGET_ID, teamId, TestDataFactory.DEFAULT_BUDGET)));

        Team updated = teamService.updateTeam(teamId, dto);

        assertThat(updated.getName()).isEqualTo(dto.getName());
        verify(financeService).update(eq(TestDataFactory.DEFAULT_BUDGET_ID), any(UpdateBudgetRequestDto.class));
        verify(teamRepository).save(updated);
    }

    @Test
    void updateTeam_shouldHandleWhenLeagueIsNull() {
        UpdateTeamRequestDto dto = TestDataFactory.createUpdateTeamRequestDto("New Team Name", TestDataFactory.DEFAULT_BUDGET);

        Team teamWithoutLeague = TestDataFactory.createTeam("Team Without League");
        teamWithoutLeague.setId(teamId);
        teamWithoutLeague.setLeague(null);
        teamWithoutLeague.setBudgetId(TestDataFactory.DEFAULT_BUDGET_ID);

        Team otherTeam = TestDataFactory.createTeam("Different Team");
        otherTeam.setId(999L);
        otherTeam.setLeague(TestDataFactory.createLeague());

        when(teamRepository.findById(teamId)).thenReturn(Optional.of(teamWithoutLeague));
        when(teamRepository.findAll()).thenReturn(List.of(teamWithoutLeague, otherTeam));

        when(financeService.update(eq(TestDataFactory.DEFAULT_BUDGET_ID), any(UpdateBudgetRequestDto.class)))
                .thenReturn(ApiResponseDto.ok("Updated", TestDataFactory.createBudgetResponseDto(TestDataFactory.DEFAULT_BUDGET_ID, teamId, TestDataFactory.DEFAULT_BUDGET)));

        Team updated = teamService.updateTeam(teamId, dto);

        assertThat(updated.getName()).isEqualTo(dto.getName());
        verify(teamRepository).save(updated);
    }

    @Test
    void updateTeam_shouldHandleWhenExistingTeamHasNoLeagueId() {
        UpdateTeamRequestDto dto = TestDataFactory.createUpdateTeamRequestDto("New Unique Name", TestDataFactory.DEFAULT_BUDGET);

        Team teamWithoutLeagueId = TestDataFactory.createTeam("Team Without League ID");
        teamWithoutLeagueId.setId(teamId);
        teamWithoutLeagueId.setBudgetId(TestDataFactory.DEFAULT_BUDGET_ID);

        Team anotherTeam = TestDataFactory.createTeam("Another Team");
        anotherTeam.setId(999L);
        anotherTeam.setLeague(TestDataFactory.createLeague());

        when(teamRepository.findById(teamId)).thenReturn(Optional.of(teamWithoutLeagueId));
        when(teamRepository.findAll()).thenReturn(List.of(teamWithoutLeagueId, anotherTeam));

        when(financeService.update(eq(TestDataFactory.DEFAULT_BUDGET_ID), any(UpdateBudgetRequestDto.class)))
                .thenReturn(ApiResponseDto.ok("Updated", TestDataFactory.createBudgetResponseDto(TestDataFactory.DEFAULT_BUDGET_ID, teamId, TestDataFactory.DEFAULT_BUDGET)));

        Team updated = teamService.updateTeam(teamId, dto);

        assertThat(updated.getName()).isEqualTo(dto.getName());
        verify(teamRepository).save(updated);
    }
}
