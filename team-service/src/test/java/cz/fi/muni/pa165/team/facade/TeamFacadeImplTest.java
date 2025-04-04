package cz.fi.muni.pa165.team.facade;

import cz.fi.muni.pa165.api.teamService.*;
import cz.fi.muni.pa165.data.model.EuropeChampionsLeague;
import cz.fi.muni.pa165.data.model.Team;
import cz.fi.muni.pa165.team.api.dto.CreateTeamRequestDto;
import cz.fi.muni.pa165.team.api.dto.UpdateLeagueRequestDto;
import cz.fi.muni.pa165.team.api.dto.UpdateTeamRequestDto;
import cz.fi.muni.pa165.team.mappers.EuropeChampionsLeagueMapper;
import cz.fi.muni.pa165.team.mappers.TeamMapper;
import cz.fi.muni.pa165.team.service.TeamService;
import cz.fi.muni.pa165.team.util.TestDataFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TeamFacadeImplTest {

    @InjectMocks
    private TeamFacadeImpl teamFacade;

    @Mock
    private TeamService teamService;

    @Mock
    private TeamMapper teamMapper;

    @Mock
    private EuropeChampionsLeagueMapper leagueMapper;

    private CreateTeamRequestDto createTeamRequestDto;
    private UpdateTeamRequestDto updateTeamRequestDto;
    private Team team;
    private TeamDto teamDto;
    private TeamDetailResponseDto teamDetailDto;

    @BeforeEach
    void setUp() {
        createTeamRequestDto = TestDataFactory.createCreateTeamRequestDto();
        updateTeamRequestDto = TestDataFactory.createUpdateTeamRequestDto();
        team = TestDataFactory.createTeam();
        teamDto = TestDataFactory.createTeamDto();
        teamDetailDto = TestDataFactory.createTeamDetailDto();
    }

    @Test
    void createTeam_shouldReturnTeamDto() {
        when(teamMapper.toEntity(createTeamRequestDto)).thenReturn(team);
        when(teamService.createTeam(team)).thenReturn(team);
        when(teamMapper.toDto(team)).thenReturn(teamDto);

        TeamDto result = teamFacade.createTeam(createTeamRequestDto);

        assertThat(result).isEqualTo(teamDto);
        verify(teamService).createTeam(team);
        verify(teamMapper).toDto(team);
    }

    @Test
    void updateTeam_shouldReturnUpdatedTeamDto() {
        UUID id = team.getId();
        when(teamMapper.toEntity(updateTeamRequestDto)).thenReturn(team);
        when(teamService.updateTeam(id, team)).thenReturn(team);
        when(teamMapper.toDto(team)).thenReturn(teamDto);

        TeamDto result = teamFacade.updateTeam(id, updateTeamRequestDto);

        assertThat(result).isEqualTo(teamDto);
        verify(teamService).updateTeam(id, team);
    }

    @Test
    void findById_shouldReturnTeamDetailDto() {
        UUID id = team.getId();
        when(teamService.findById(id)).thenReturn(team);
        when(teamMapper.toTeamDetailDto(team)).thenReturn(teamDetailDto);

        TeamDetailResponseDto result = teamFacade.findById(id);

        assertThat(result).isEqualTo(teamDetailDto);
        verify(teamService).findById(id);
    }

    @Test
    void findAll_shouldReturnListOfTeams() {
        List<Team> teams = List.of(team);
        TeamWithLeagueAndManagerDto dto = TestDataFactory.createTeamWithLeagueAndManagerDto();

        when(teamService.findAll()).thenReturn(teams);
        when(teamMapper.toTeamWithLeagueAndManagerDto(team)).thenReturn(dto);

        List<TeamWithLeagueAndManagerDto> result = teamFacade.findAll();

        assertThat(result).containsExactly(dto);
        verify(teamService).findAll();
    }

    @Test
    void findByLeagueId_shouldReturnTeamsFromLeague() {
        UUID leagueId = TestDataFactory.DEFAULT_LEAGUE_ID;
        List<Team> teams = List.of(team);
        TeamWithLeagueAndManagerDto dto = TestDataFactory.createTeamWithLeagueAndManagerDto();

        when(teamService.findByLeagueId(leagueId)).thenReturn(teams);
        when(teamMapper.toTeamWithLeagueAndManagerDto(team)).thenReturn(dto);

        List<TeamWithLeagueAndManagerDto> result = teamFacade.findByLeagueId(leagueId);

        assertThat(result).containsExactly(dto);
        verify(teamService).findByLeagueId(leagueId);
    }

    @Test
    void assignManager_shouldCallService() {
        UUID teamId = TestDataFactory.DEFAULT_TEAM_ID;
        UUID managerId = TestDataFactory.DEFAULT_MANAGER_ID;

        teamFacade.assignManager(teamId, managerId);

        verify(teamService).assignManager(teamId, managerId);
    }

    @Test
    void removeManager_shouldCallService() {
        UUID teamId = TestDataFactory.DEFAULT_TEAM_ID;

        teamFacade.removeManager(teamId);

        verify(teamService).removeManager(teamId);
    }

    @Test
    void assignPlayer_shouldCallService() {
        UUID teamId = TestDataFactory.DEFAULT_TEAM_ID;
        UUID playerId = TestDataFactory.DEFAULT_PLAYER_ID;

        teamFacade.assignPlayer(teamId, playerId);

        verify(teamService).assignPlayer(teamId, playerId);
    }

    @Test
    void removePlayer_shouldCallService() {
        UUID teamId = TestDataFactory.DEFAULT_TEAM_ID;
        UUID playerId = TestDataFactory.DEFAULT_PLAYER_ID;

        teamFacade.removePlayer(teamId, playerId);

        verify(teamService).removePlayer(teamId, playerId);
    }

    @Test
    void transferPlayer_shouldCallService() {
        UUID fromTeamId = TestDataFactory.DEFAULT_TEAM_ID;
        UUID toTeamId = UUID.randomUUID();
        UUID playerId = TestDataFactory.DEFAULT_PLAYER_ID;

        teamFacade.transferPlayer(fromTeamId, toTeamId, playerId);

        verify(teamService).transferPlayer(fromTeamId, toTeamId, playerId);
    }

    @Test
    void assignTeamToLeague_shouldCallService() {
        UUID teamId = TestDataFactory.DEFAULT_TEAM_ID;
        UUID leagueId = TestDataFactory.DEFAULT_LEAGUE_ID;

        teamFacade.assignTeamToLeague(teamId, leagueId);

        verify(teamService).assignTeamToLeague(teamId, leagueId);
    }

    @Test
    void removeTeamFromLeague_shouldCallService() {
        UUID teamId = TestDataFactory.DEFAULT_TEAM_ID;

        teamFacade.removeTeamFromLeague(teamId);

        verify(teamService).removeTeamFromLeague(teamId);
    }

    @Test
    void deleteTeam_shouldCallService() {
        UUID teamId = TestDataFactory.DEFAULT_TEAM_ID;

        teamFacade.deleteTeam(teamId);

        verify(teamService).deleteTeam(teamId);
    }

    @Test
    void getPlayerIdsFromTeam_shouldReturnListOfUUIDs() {
        UUID teamId = TestDataFactory.DEFAULT_TEAM_ID;
        List<UUID> expected = List.of(TestDataFactory.DEFAULT_PLAYER_ID);

        when(teamService.getPlayerIdsFromTeam(teamId)).thenReturn(expected);

        List<UUID> result = teamFacade.getPlayerIdsFromTeam(teamId);

        assertThat(result).isEqualTo(expected);
        verify(teamService).getPlayerIdsFromTeam(teamId);
    }

    @Test
    void getTeamRosterWithStats_shouldReturnDto() {
        UUID teamId = TestDataFactory.DEFAULT_TEAM_ID;
        TeamPlayersStatsResponseDto expected = new TeamPlayersStatsResponseDto();

        when(teamService.getTeamRosterWithStats(teamId)).thenReturn(expected);

        TeamPlayersStatsResponseDto result = teamFacade.getTeamRosterWithStats(teamId);

        assertThat(result).isEqualTo(expected);
        verify(teamService).getTeamRosterWithStats(teamId);
    }

    @Test
    void findAvailableTeams_shouldReturnAvailableTeams() {
        List<Team> teams = List.of(team);
        TeamWithLeagueAndManagerDto dto = TestDataFactory.createTeamWithLeagueAndManagerDto();

        when(teamService.findAvailableTeams()).thenReturn(teams);
        when(teamMapper.toTeamWithLeagueAndManagerDto(team)).thenReturn(dto);

        List<TeamWithLeagueAndManagerDto> result = teamFacade.findAvailableTeams();

        assertThat(result).containsExactly(dto);
        verify(teamService).findAvailableTeams();
    }

    @Test
    void createLeague_shouldReturnDto() {
        LeagueWithoutTeamsDto input = TestDataFactory.createLeagueWithoutTeamsDto();
        EuropeChampionsLeague league = TestDataFactory.createLeague();
        EuropeChampionsLeagueDto expectedDto = new EuropeChampionsLeagueDto();

        when(leagueMapper.toEntity(input)).thenReturn(league);
        when(teamService.createLeague(league)).thenReturn(league);
        when(leagueMapper.toDto(league)).thenReturn(expectedDto);

        EuropeChampionsLeagueDto result = teamFacade.createLeague(input);

        assertThat(result).isEqualTo(expectedDto);
        verify(teamService).createLeague(league);
    }

    @Test
    void updateLeague_shouldReturnUpdatedDto() {
        UUID leagueId = TestDataFactory.DEFAULT_LEAGUE_ID;
        UpdateLeagueRequestDto input = new UpdateLeagueRequestDto("Updated League", "Czechia");
        EuropeChampionsLeague updated = TestDataFactory.createLeague();
        EuropeChampionsLeagueDto expectedDto = new EuropeChampionsLeagueDto();

        when(leagueMapper.toEntity(input)).thenReturn(updated);
        when(teamService.updateLeague(leagueId, updated)).thenReturn(updated);
        when(leagueMapper.toDto(updated)).thenReturn(expectedDto);

        EuropeChampionsLeagueDto result = teamFacade.updateLeague(leagueId, input);

        assertThat(result).isEqualTo(expectedDto);
        verify(teamService).updateLeague(leagueId, updated);
    }

    @Test
    void findLeagueById_shouldReturnDto() {
        UUID leagueId = TestDataFactory.DEFAULT_LEAGUE_ID;
        EuropeChampionsLeague league = TestDataFactory.createLeague();
        EuropeChampionsLeagueDto expectedDto = new EuropeChampionsLeagueDto();

        when(teamService.findLeagueById(leagueId)).thenReturn(league);
        when(leagueMapper.toDto(league)).thenReturn(expectedDto);

        EuropeChampionsLeagueDto result = teamFacade.findLeagueById(leagueId);

        assertThat(result).isEqualTo(expectedDto);
        verify(teamService).findLeagueById(leagueId);
    }

    @Test
    void findAllLeagues_shouldReturnListOfDtos() {
        EuropeChampionsLeague league = TestDataFactory.createLeague();
        LeagueWithoutTeamsDto dto = TestDataFactory.createLeagueWithoutTeamsDto();

        when(teamService.findAllLeagues()).thenReturn(List.of(league));
        when(leagueMapper.toShortDto(league)).thenReturn(dto);

        List<LeagueWithoutTeamsDto> result = teamFacade.findAllLeagues();

        assertThat(result).containsExactly(dto);
        verify(teamService).findAllLeagues();
    }

    @Test
    void deleteLeague_shouldCallService() {
        UUID leagueId = TestDataFactory.DEFAULT_LEAGUE_ID;

        teamFacade.deleteLeague(leagueId);

        verify(teamService).deleteLeague(leagueId);
    }
}