package cz.fi.muni.pa165.team.service;

import cz.fi.muni.pa165.team.api.dto.PlayerWithStatsOnlyResponseDto;
import cz.fi.muni.pa165.team.api.dto.TeamPlayersStatsResponseDto;
import cz.fi.muni.pa165.team.data.model.EuropeChampionsLeague;
import cz.fi.muni.pa165.team.data.model.Manager;
import cz.fi.muni.pa165.team.data.model.Player;
import cz.fi.muni.pa165.team.data.model.Team;
import cz.fi.muni.pa165.team.data.repository.EuropeChampionsLeagueRepository;
import cz.fi.muni.pa165.team.data.repository.ManagerRepository;
import cz.fi.muni.pa165.team.data.repository.PlayerRepository;
import cz.fi.muni.pa165.team.data.repository.TeamRepository;
import cz.fi.muni.pa165.team.exceptions.ConflictException;
import cz.fi.muni.pa165.team.exceptions.ResourceNotFoundException;
import cz.fi.muni.pa165.team.util.TestDataFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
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
    private PlayerRepository playerRepository;

    @Mock
    private ManagerRepository managerRepository;

    @InjectMocks
    private TeamServiceImpl service;

    private Team teamOne;
    private Team teamTwo;

    @BeforeEach
    void setUp() {
        teamOne = TestDataFactory.createTeamEntityOne();
        teamTwo = TestDataFactory.createTeamEntityTwo();
    }

    @Test
    void createTeam_teamWithSameNameInSameLeague_throwsConflictException() {
        when(teamRepository.findAll()).thenReturn(List.of(teamOne));

        Team newTeam = TestDataFactory.createTeamEntityOne();

        assertThatThrownBy(() -> service.createTeam(newTeam))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("already exists in this league");
    }

    @Test
    void updateTeam_existingTeam_successfullyUpdates() {
        when(teamRepository.findById(teamOne.getId())).thenReturn(Optional.of(teamOne));
        when(teamRepository.findAll()).thenReturn(List.of(teamOne));

        Team updated = new Team();
        updated.setName("Updated Name");
        updated.setBudget(1_500_000f);

        Team result = service.updateTeam(teamOne.getId(), updated);

        assertThat(result.getName()).isEqualTo("Updated Name");
        assertThat(result.getBudget()).isEqualTo(1_500_000f);
        verify(teamRepository).save(teamOne);
    }

    @Test
    void findById_teamDoesNotExist_throwsResourceNotFound() {
        UUID unknownId = UUID.randomUUID();
        when(teamRepository.findById(unknownId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(unknownId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("not found");
    }

    @Test
    void findByManagerId_noTeamAssignedToManager_throwsResourceNotFound() {
        when(teamRepository.findAll()).thenReturn(List.of(teamTwo));

        assertThatThrownBy(() -> service.findByManagerId(TestDataFactory.MANAGER_ID))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("No team found for manager ID");
    }

    @Test
    void findAvailableTeams_allTeamsHaveManagers_returnsEmptyList() {
        when(teamRepository.findAll()).thenReturn(List.of(teamOne));

        List<Team> available = service.findAvailableTeams();

        assertThat(available).isEmpty();
    }

    @Test
    void assignPlayer_playerAlreadyAssignedToTeam_throwsConflictException() {
        Player player = TestDataFactory.createPlayerEntity();
        player.setTeam(new Team());

        when(teamRepository.findById(teamOne.getId())).thenReturn(Optional.of(teamOne));
        when(playerRepository.findById(player.getId())).thenReturn(Optional.of(player));

        assertThatThrownBy(() -> service.assignPlayer(teamOne.getId(), player.getId()))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("already assigned to a team");
    }

    @Test
    void removePlayer_playerNotInTeam_throwsConflictException() {
        Player player = TestDataFactory.createPlayerEntity();
        Team teamWithoutPlayer = TestDataFactory.createTeamEntityTwo();

        when(teamRepository.findById(teamWithoutPlayer.getId())).thenReturn(Optional.of(teamWithoutPlayer));
        when(playerRepository.findById(player.getId())).thenReturn(Optional.of(player));

        assertThatThrownBy(() -> service.removePlayer(teamWithoutPlayer.getId(), player.getId()))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("Player is not part of the team");
    }

    @Test
    void transferPlayer_sameTeam_throwsConflictException() {
        UUID sameId = TestDataFactory.TEAM_ID_1;

        assertThatThrownBy(() -> service.transferPlayer(sameId, sameId, TestDataFactory.PLAYER_ID))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("Cannot transfer player to the same team");
    }

    @Test
    void transferPlayer_playerNotInFromTeam_throwsConflictException() {
        Team fromTeam = TestDataFactory.createTeamEntityOne();
        fromTeam.setPlayers(new ArrayList<>());

        Team toTeam = TestDataFactory.createTeamEntityTwo();

        Player player = TestDataFactory.createPlayerEntity();
        player.setTeam(fromTeam);

        when(teamRepository.findById(fromTeam.getId())).thenReturn(Optional.of(fromTeam));
        when(teamRepository.findById(toTeam.getId())).thenReturn(Optional.of(toTeam));
        when(playerRepository.findById(player.getId())).thenReturn(Optional.of(player));

        assertThatThrownBy(() -> service.transferPlayer(fromTeam.getId(), toTeam.getId(), player.getId()))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("Player is not part of the source team");
    }

    @Test
    void assignPlayer_successfullyAssignsPlayer() {
        Player player = TestDataFactory.createPlayerEntity();
        player.setTeam(null);

        teamOne.setPlayers(new ArrayList<>());

        when(teamRepository.findById(teamOne.getId())).thenReturn(Optional.of(teamOne));
        when(playerRepository.findById(player.getId())).thenReturn(Optional.of(player));

        service.assignPlayer(teamOne.getId(), player.getId());

        assertThat(player.getTeam()).isEqualTo(teamOne);
        assertThat(teamOne.getPlayers()).contains(player);
        verify(playerRepository).save(player);
        verify(teamRepository).save(teamOne);
    }

    @Test
    void assignManager_teamAlreadyHasManager_throwsConflictException() {
        Manager newManager = TestDataFactory.createManagerEntity();
        newManager.setTeam(null);

        when(teamRepository.findById(teamOne.getId())).thenReturn(Optional.of(teamOne));
        when(managerRepository.findById(newManager.getId())).thenReturn(Optional.of(newManager));

        assertThatThrownBy(() -> service.assignManager(teamOne.getId(), newManager.getId()))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("Team already has a manager");
    }

    @Test
    void assignManager_managerAlreadyAssignedToOtherTeam_throwsConflictException() {
        Manager manager = TestDataFactory.createManagerEntity();
        manager.setTeam(new Team());

        teamTwo.setManager(null);

        when(teamRepository.findById(teamTwo.getId())).thenReturn(Optional.of(teamTwo));
        when(managerRepository.findById(manager.getId())).thenReturn(Optional.of(manager));

        assertThatThrownBy(() -> service.assignManager(teamTwo.getId(), manager.getId()))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("Manager is already assigned to another team");
    }

    @Test
    void removeManager_teamWithoutManager_shouldNotFail() {
        teamTwo.setManager(null);

        when(teamRepository.findById(teamTwo.getId())).thenReturn(Optional.of(teamTwo));

        service.removeManager(teamTwo.getId());

        assertThat(teamTwo.getManager()).isNull();
        verify(teamRepository).save(teamTwo);
        verify(managerRepository, never()).save(any());
    }

    @Test
    void assignManager_successfullyAssignsManager() {
        Manager manager = TestDataFactory.createManagerEntity();
        manager.setTeam(null);
        teamTwo.setManager(null);

        when(teamRepository.findById(teamTwo.getId())).thenReturn(Optional.of(teamTwo));
        when(managerRepository.findById(manager.getId())).thenReturn(Optional.of(manager));

        service.assignManager(teamTwo.getId(), manager.getId());

        assertThat(teamTwo.getManager()).isEqualTo(manager);
        assertThat(manager.getTeam()).isEqualTo(teamTwo);

        verify(teamRepository).save(teamTwo);
        verify(managerRepository).save(manager);
    }

    @Test
    void createLeague_leagueWithSameNameAlreadyExists_throwsConflictException() {
        EuropeChampionsLeague existing = TestDataFactory.createLeagueEntity();
        EuropeChampionsLeague newLeague = TestDataFactory.createLeagueEntity();

        when(leagueRepository.findAll()).thenReturn(List.of(existing));

        assertThatThrownBy(() -> service.createLeague(newLeague))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("already exists");
    }

    @Test
    void updateLeague_leagueWithSameNameAlreadyExists_throwsConflictException() {
        EuropeChampionsLeague existing = TestDataFactory.createLeagueEntity();
        EuropeChampionsLeague another = new EuropeChampionsLeague();
        another.setId(UUID.randomUUID());
        another.setName(existing.getName());
        another.setCountry("Other");

        when(leagueRepository.findById(existing.getId())).thenReturn(Optional.of(existing));
        when(leagueRepository.findAll()).thenReturn(List.of(existing, another));

        assertThatThrownBy(() -> service.updateLeague(existing.getId(), another))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("already exists");
    }

    @Test
    void deleteLeague_leagueDoesNotExist_throwsResourceNotFound() {
        UUID id = UUID.randomUUID();
        when(leagueRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.deleteLeague(id))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("not found");
    }

    @Test
    void findLeagueById_leagueExists_returnsLeague() {
        EuropeChampionsLeague league = TestDataFactory.createLeagueEntity();

        when(leagueRepository.findById(league.getId())).thenReturn(Optional.of(league));

        EuropeChampionsLeague found = service.findLeagueById(league.getId());

        assertThat(found).isEqualTo(league);
    }

    @Test
    void createLeague_successfullyCreatesLeague() {
        EuropeChampionsLeague league = TestDataFactory.createLeagueEntity();
        league.setName("Brand New League");

        when(leagueRepository.findAll()).thenReturn(List.of());

        EuropeChampionsLeague created = service.createLeague(league);

        assertThat(created.getId()).isNotNull();
        assertThat(created.getTeams()).isEmpty();
        verify(leagueRepository).save(created);
    }

    @Test
    void getPlayerIdsFromTeam_teamDoesNotExist_throwsResourceNotFound() {
        UUID unknownId = UUID.randomUUID();
        when(teamRepository.findById(unknownId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getPlayerIdsFromTeam(unknownId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("not found");
    }

    @Test
    void getPlayerIdsFromTeam_returnsCorrectIds() {
        Player player = TestDataFactory.createPlayerEntity();
        teamOne.setPlayers(List.of(player));

        when(teamRepository.findById(teamOne.getId())).thenReturn(Optional.of(teamOne));

        List<UUID> ids = service.getPlayerIdsFromTeam(teamOne.getId());

        assertThat(ids).containsExactly(player.getId());
    }

    @Test
    void getTeamRosterWithStats_returnsPlayerStatsList() {
        Player player = TestDataFactory.createPlayerEntity();
        player.setStrength(85);
        teamOne.setPlayers(List.of(player));

        when(teamRepository.findById(teamOne.getId())).thenReturn(Optional.of(teamOne));

        TeamPlayersStatsResponseDto dto = service.getTeamRosterWithStats(teamOne.getId());

        assertThat(dto.getTeamId()).isEqualTo(teamOne.getId());
        assertThat(dto.getPlayers()).hasSize(1);
        PlayerWithStatsOnlyResponseDto stats = dto.getPlayers().get(0);
        assertThat(stats.getId()).isEqualTo(player.getId());
        assertThat(stats.getStrength()).isEqualTo(85);
    }

    @Test
    void deleteTeam_teamWithManagerAndPlayers_removesAllLinksAndDeletes() {
        Manager manager = TestDataFactory.createManagerEntity();
        Player player = TestDataFactory.createPlayerEntity();

        manager.setTeam(teamOne);
        player.setTeam(teamOne);
        teamOne.setManager(manager);
        teamOne.setPlayers(List.of(player));

        when(teamRepository.findById(teamOne.getId())).thenReturn(Optional.of(teamOne));

        service.deleteTeam(teamOne.getId());

        assertThat(player.getTeam()).isNull();
        assertThat(manager.getTeam()).isNull();

        verify(playerRepository).save(player);
        verify(managerRepository).save(manager);
        verify(teamRepository).delete(teamOne.getId());
    }

    @Test
    void getTeamRosterWithStats_teamWithoutPlayers_returnsEmptyList() {
        teamOne.setPlayers(List.of());
        when(teamRepository.findById(teamOne.getId())).thenReturn(Optional.of(teamOne));

        TeamPlayersStatsResponseDto dto = service.getTeamRosterWithStats(teamOne.getId());

        assertThat(dto.getTeamId()).isEqualTo(teamOne.getId());
        assertThat(dto.getPlayers()).isEmpty();
    }
}
