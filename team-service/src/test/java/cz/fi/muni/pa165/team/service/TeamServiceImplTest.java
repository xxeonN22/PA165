package cz.fi.muni.pa165.team.service;

import cz.fi.muni.pa165.api.commonDto.ApiResponseDto;
import cz.fi.muni.pa165.api.playerService.PlayerResponseDto;
import cz.fi.muni.pa165.api.teamService.TeamSimpleResponseDto;
import cz.fi.muni.pa165.api.userService.UserResponseDto;
import cz.fi.muni.pa165.data.enums.UserRole;
import cz.fi.muni.pa165.data.model.EuropeChampionsLeague;
import cz.fi.muni.pa165.data.model.Manager;
import cz.fi.muni.pa165.data.model.Team;
import cz.fi.muni.pa165.exceptions.ConflictException;
import cz.fi.muni.pa165.exceptions.ResourceNotFoundException;
import cz.fi.muni.pa165.team.api.dto.AssignPlayerTeamRequestDto;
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

import java.util.List;
import java.util.Optional;
import java.util.UUID;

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

    @BeforeEach
    void setUp() {
        team = TestDataFactory.createTeam();
        league = TestDataFactory.createLeague();
    }

    @Test
    void createTeam_shouldCreateSuccessfully() {
        when(teamRepository.findAll()).thenReturn(List.of());

        Team newTeam = team.toBuilder().id(null).build();
        Team savedTeam = team.toBuilder().id(UUID.randomUUID()).build();

        Team result = teamService.createTeam(newTeam);

        assertThat(result.getId()).isNotNull();
        verify(teamRepository).save(any(Team.class));
    }

    @Test
    void createTeam_shouldThrowConflict_whenNameAlreadyExistsInLeague() {
        when(teamRepository.findAll()).thenReturn(List.of(team));

        Team duplicate = team.toBuilder().id(null).build();

        assertThatThrownBy(() -> teamService.createTeam(duplicate))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("already exists in this league");
    }

    @Test
    void updateTeam_shouldUpdateSuccessfully() {
        UUID teamId = team.getId();
        when(teamRepository.findById(teamId)).thenReturn(Optional.of(team));
        when(teamRepository.findAll()).thenReturn(List.of(team));

        Team updated = team.toBuilder().name("New Name").budget(3_000_000f).build();
        Team result = teamService.updateTeam(teamId, updated);

        assertThat(result.getName()).isEqualTo("New Name");
        assertThat(result.getBudget()).isEqualTo(3_000_000f);
        verify(teamRepository).save(result);
    }

    @Test
    void updateTeam_shouldThrowConflict_whenNameAlreadyUsedInLeague() {
        UUID teamId = team.getId();
        Team otherTeam = team.toBuilder().id(UUID.randomUUID()).name("New Name").build();

        when(teamRepository.findById(teamId)).thenReturn(Optional.of(team));
        when(teamRepository.findAll()).thenReturn(List.of(team, otherTeam));

        Team updateAttempt = team.toBuilder().name("New Name").build();

        assertThatThrownBy(() -> teamService.updateTeam(teamId, updateAttempt))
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
        UUID unknownId = UUID.randomUUID();
        when(teamRepository.findById(unknownId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> teamService.findById(unknownId))
                .isInstanceOf(ResourceNotFoundException.class)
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
        Team withManager = team;
        Team withoutManager = team.toBuilder()
                .id(UUID.randomUUID())
                .name("HC Poprad")
                .manager(null)
                .build();

        when(teamRepository.findAll()).thenReturn(List.of(withManager, withoutManager));

        List<Team> available = teamService.findAvailableTeams();

        assertThat(available).containsExactly(withoutManager);
    }

    @Test
    void findByLeagueId_shouldReturnTeamsInLeague() {
        when(teamRepository.findAll()).thenReturn(List.of(team));

        List<Team> result = teamService.findByLeagueId(team.getLeague().getId());

        assertThat(result).containsExactly(team);
    }

    @Test
    void assignManager_shouldSucceed() {
        when(teamRepository.findById(team.getId())).thenReturn(Optional.of(team));
        UserResponseDto userDto = new UserResponseDto();
        userDto.setId(TestDataFactory.DEFAULT_MANAGER_ID);
        userDto.setRole(UserRole.valueOf("MANAGER"));

        when(userService.getUserById(userDto.getId()))
                .thenReturn(ApiResponseDto.ok("User found", userDto));
        when(managerMapper.toEntity(userDto)).thenReturn(TestDataFactory.createManager());

        team.setManager(null);
        teamService.assignManager(team.getId(), userDto.getId());

        verify(teamRepository).save(any(Team.class));
    }

    @Test
    void assignManager_shouldThrow_whenTeamAlreadyHasManager() {
        when(teamRepository.findById(team.getId())).thenReturn(Optional.of(team));

        assertThatThrownBy(() -> teamService.assignManager(team.getId(), UUID.randomUUID()))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("already has a manager");
    }

    @Test
    void assignManager_shouldThrow_whenUserNotManagerRole() {
        team.setManager(null);
        when(teamRepository.findById(team.getId())).thenReturn(Optional.of(team));

        UserResponseDto userDto = new UserResponseDto();
        userDto.setId(UUID.randomUUID());
        userDto.setRole(UserRole.valueOf("ADMIN"));

        when(userService.getUserById(userDto.getId()))
                .thenReturn(ApiResponseDto.ok("User found", userDto));

        assertThatThrownBy(() -> teamService.assignManager(team.getId(), userDto.getId()))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("not a manager");
    }

    @Test
    void assignManager_shouldThrow_whenManagerAlreadyAssigned() {
        team.setManager(null);
        when(teamRepository.findById(team.getId())).thenReturn(Optional.of(team));

        UserResponseDto userDto = new UserResponseDto();
        userDto.setId(UUID.randomUUID());
        userDto.setRole(UserRole.valueOf("MANAGER"));

        Manager existing = TestDataFactory.createManager();
        existing.setTeam(new Team());

        when(userService.getUserById(userDto.getId()))
                .thenReturn(ApiResponseDto.ok("User found", userDto));
        when(managerMapper.toEntity(userDto)).thenReturn(existing);

        assertThatThrownBy(() -> teamService.assignManager(team.getId(), userDto.getId()))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("already assigned");
    }

    @Test
    void removeManager_shouldSucceed() {
        team.setManager(TestDataFactory.createManager());
        when(teamRepository.findById(team.getId())).thenReturn(Optional.of(team));

        teamService.removeManager(team.getId());

        verify(teamRepository).save(team);
        assertThat(team.getManager()).isNull();
    }

    @Test
    void assignPlayer_shouldSucceed() {
        UUID teamId = team.getId();
        UUID playerId = TestDataFactory.DEFAULT_PLAYER_ID;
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
    void assignPlayer_shouldThrow_whenAlreadyAssigned() {
        UUID teamId = team.getId();
        UUID playerId = TestDataFactory.DEFAULT_PLAYER_ID;

        when(teamRepository.findById(teamId)).thenReturn(Optional.of(team));

        PlayerResponseDto player = new PlayerResponseDto();
        player.setId(playerId);
        player.setTeam(new TeamSimpleResponseDto());
        player.getTeam().setId(UUID.randomUUID());

        when(playerService.getPlayerById(playerId)).thenReturn(ApiResponseDto.ok("Player", player));

        assertThatThrownBy(() -> teamService.assignPlayer(teamId, playerId))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("already assigned");
    }

    @Test
    void removePlayer_shouldSucceed() {
        UUID teamId = team.getId();
        UUID playerId = TestDataFactory.DEFAULT_PLAYER_ID;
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
    void removePlayer_shouldThrow_whenPlayerNotInTeam() {
        UUID teamId = team.getId();
        UUID playerId = TestDataFactory.DEFAULT_PLAYER_ID;
        when(teamRepository.findById(teamId)).thenReturn(Optional.of(team));

        PlayerResponseDto player = new PlayerResponseDto();
        player.setId(playerId);
        player.setTeam(null);

        when(playerService.getPlayerById(playerId)).thenReturn(ApiResponseDto.ok("Player", player));

        assertThatThrownBy(() -> teamService.removePlayer(teamId, playerId))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("not part of the team");
    }

    @Test
    void transferPlayer_shouldThrow_whenSameTeam() {
        UUID sameId = team.getId();
        assertThatThrownBy(() -> teamService.transferPlayer(sameId, sameId, UUID.randomUUID()))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("same team");
    }

    @Test
    void transferPlayer_shouldThrow_whenPlayerNotAssignedAnywhere() {
        UUID fromId = team.getId();
        UUID toId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();

        team.setPlayers(List.of(TestDataFactory.createPlayer()));
        when(teamRepository.findById(fromId)).thenReturn(Optional.of(team));
        when(teamRepository.findById(toId)).thenReturn(Optional.of(team.toBuilder().id(toId).build()));

        PlayerResponseDto dto = new PlayerResponseDto();
        dto.setId(playerId);
        dto.setTeam(null);

        when(playerService.getPlayerById(playerId)).thenReturn(ApiResponseDto.ok("Player", dto));

        assertThatThrownBy(() -> teamService.transferPlayer(fromId, toId, playerId))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("not assigned");
    }

    @Test
    void transferPlayer_shouldThrow_whenPlayerNotInFromTeam() {
        UUID fromId = team.getId();
        UUID toId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();

        team.setPlayers(List.of());
        when(teamRepository.findById(fromId)).thenReturn(Optional.of(team));
        when(teamRepository.findById(toId)).thenReturn(Optional.of(team.toBuilder().id(toId).build()));

        TeamSimpleResponseDto teamDto = new TeamSimpleResponseDto();
        teamDto.setId(fromId);

        PlayerResponseDto dto = PlayerResponseDto.builder().id(playerId).team(teamDto).build();
        when(playerService.getPlayerById(playerId)).thenReturn(ApiResponseDto.ok("Player", dto));

        assertThatThrownBy(() -> teamService.transferPlayer(fromId, toId, playerId))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("not part of the source team");
    }

    @Test
    void assignTeamToLeague_shouldSucceed() {
        UUID leagueId = league.getId();
        when(teamRepository.findById(team.getId())).thenReturn(Optional.of(team));
        when(leagueRepository.findById(leagueId)).thenReturn(Optional.of(league));

        teamService.assignTeamToLeague(team.getId(), leagueId);

        verify(teamRepository).save(team);
        assertThat(team.getLeague()).isEqualTo(league);
    }

    @Test
    void removeTeamFromLeague_shouldSucceed() {
        when(teamRepository.findById(team.getId())).thenReturn(Optional.of(team));
        teamService.removeTeamFromLeague(team.getId());

        verify(teamRepository).save(team);
        assertThat(team.getLeague()).isNull();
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
    void deleteTeam_shouldDeleteAndUnassignManagerAndPlayers() {
        UUID teamId = team.getId();
        Manager manager = TestDataFactory.createManager();
        team.setManager(manager);
        manager.setTeam(team);

        when(teamRepository.findById(teamId)).thenReturn(Optional.of(team));

        teamService.deleteTeam(teamId);

        verify(playerService).unassignPlayersFromTeam(teamId);
        verify(teamRepository).delete(teamId);
        assertThat(manager.getTeam()).isNull();
    }

    @Test
    void createLeague_shouldSucceed() {
        EuropeChampionsLeague leagueToCreate = league.toBuilder().id(null).build();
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
        UUID leagueId = league.getId();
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
        UUID id = league.getId();
        EuropeChampionsLeague other = league.toBuilder().id(UUID.randomUUID()).name("New League").build();

        when(leagueRepository.findById(id)).thenReturn(Optional.of(league));
        when(leagueRepository.findAll()).thenReturn(List.of(league, other));

        EuropeChampionsLeague attempt = league.toBuilder().name("New League").build();

        assertThatThrownBy(() -> teamService.updateLeague(id, attempt))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("already exists");
    }

    @Test
    void deleteLeague_shouldSucceed() {
        UUID leagueId = league.getId();
        Team teamInLeague = team.toBuilder().league(league).build();

        when(leagueRepository.findById(leagueId)).thenReturn(Optional.of(league));
        when(teamRepository.findAll()).thenReturn(List.of(teamInLeague));

        teamService.deleteLeague(leagueId);

        verify(leagueRepository).delete(leagueId);
        verify(teamRepository).save(any());
    }

    @Test
    void deleteLeague_shouldThrow_whenNotFound() {
        UUID id = UUID.randomUUID();
        when(leagueRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> teamService.deleteLeague(id))
                .isInstanceOf(ResourceNotFoundException.class)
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
        UUID id = UUID.randomUUID();
        when(leagueRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> teamService.findLeagueById(id))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("not found");
    }

    @Test
    void findAllLeagues_shouldReturnAll() {
        when(leagueRepository.findAll()).thenReturn(List.of(league));

        List<EuropeChampionsLeague> result = teamService.findAllLeagues();

        assertThat(result).containsExactly(league);
    }
}
