package cz.fi.muni.pa165.team.facade;

import cz.fi.muni.pa165.team.api.dto.EuropeChampionsLeagueDto;
import cz.fi.muni.pa165.team.api.dto.TeamDto;
import cz.fi.muni.pa165.team.api.dto.TeamPlayersStatsResponseDto;
import cz.fi.muni.pa165.team.api.dto.TeamSimpleResponseDto;
import cz.fi.muni.pa165.team.data.model.EuropeChampionsLeague;
import cz.fi.muni.pa165.team.data.model.Team;
import cz.fi.muni.pa165.team.exceptions.ConflictException;
import cz.fi.muni.pa165.team.exceptions.ResourceNotFoundException;
import cz.fi.muni.pa165.team.mappers.EuropeChampionsLeagueMapper;
import cz.fi.muni.pa165.team.mappers.TeamMapper;
import cz.fi.muni.pa165.team.service.TeamService;
import cz.fi.muni.pa165.team.util.TestDataFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TeamFacadeImplTest {

    @Mock
    private TeamService teamService;

    @Mock
    private TeamMapper teamMapper;

    @Mock
    private EuropeChampionsLeagueMapper leagueMapper;

    @InjectMocks
    private TeamFacadeImpl teamFacade;

    @Test
    void createTeam_validInput_returnsTeamDto() {
        TeamDto inputDto = TestDataFactory.createTeamDtoOne();
        Team entity = TestDataFactory.createTeamEntityOne();
        TeamDto resultDto = TestDataFactory.createTeamDtoOne();

        when(teamMapper.toEntity(inputDto)).thenReturn(entity);
        when(teamService.createTeam(entity)).thenReturn(entity);
        when(teamMapper.toDto(entity)).thenReturn(resultDto);

        TeamDto result = teamFacade.createTeam(inputDto);

        assertThat(result).isEqualTo(resultDto);
    }

    @Test
    void createTeam_duplicateNameInLeague_throwsConflictException() {
        TeamDto inputDto = TestDataFactory.createTeamDtoOne();
        Team entity = TestDataFactory.createTeamEntityOne();

        when(teamMapper.toEntity(inputDto)).thenReturn(entity);
        when(teamService.createTeam(entity)).thenThrow(new ConflictException("Team already exists"));

        assertThatThrownBy(() -> teamFacade.createTeam(inputDto))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("Team already exists");
    }

    @Test
    void findById_existingTeam_returnsDto() {
        Team entity = TestDataFactory.createTeamEntityOne();
        TeamDto dto = TestDataFactory.createTeamDtoOne();

        when(teamService.findById(entity.getId())).thenReturn(entity);
        when(teamMapper.toDto(entity)).thenReturn(dto);

        TeamDto result = teamFacade.findById(entity.getId());

        assertThat(result).isEqualTo(dto);
    }

    @Test
    void findById_teamNotFound_throwsResourceNotFound() {
        UUID id = TestDataFactory.TEAM_ID_1;

        when(teamService.findById(id)).thenThrow(new ResourceNotFoundException("Team not found"));

        assertThatThrownBy(() -> teamFacade.findById(id))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Team not found");
    }

    @Test
    void updateTeam_validInput_returnsUpdatedDto() {
        UUID id = TestDataFactory.TEAM_ID_1;
        TeamDto dto = TestDataFactory.createTeamDtoOne();
        Team entity = TestDataFactory.createTeamEntityOne();

        when(teamMapper.toEntity(dto)).thenReturn(entity);
        when(teamService.updateTeam(id, entity)).thenReturn(entity);
        when(teamMapper.toDto(entity)).thenReturn(dto);

        TeamDto result = teamFacade.updateTeam(id, dto);

        assertThat(result).isEqualTo(dto);
    }

    @Test
    void updateTeam_teamNotFound_throwsException() {
        UUID id = TestDataFactory.TEAM_ID_1;
        TeamDto dto = TestDataFactory.createTeamDtoOne();
        Team entity = TestDataFactory.createTeamEntityOne();

        when(teamMapper.toEntity(dto)).thenReturn(entity);
        when(teamService.updateTeam(id, entity)).thenThrow(new ResourceNotFoundException("Team not found"));

        assertThatThrownBy(() -> teamFacade.updateTeam(id, dto))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Team not found");
    }

    @Test
    void assignManager_validInput_callsServiceSuccessfully() {
        UUID teamId = TestDataFactory.TEAM_ID_1;
        UUID managerId = TestDataFactory.MANAGER_ID;

        teamFacade.assignManager(teamId, managerId);

        verify(teamService).assignManager(teamId, managerId);
    }

    @Test
    void assignManager_serviceThrowsConflict_propagatesException() {
        UUID teamId = TestDataFactory.TEAM_ID_1;
        UUID managerId = TestDataFactory.MANAGER_ID;

        doThrow(new ConflictException("Manager already assigned")).when(teamService)
                .assignManager(teamId, managerId);

        assertThatThrownBy(() -> teamFacade.assignManager(teamId, managerId))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("Manager already assigned");
    }

    @Test
    void removeManager_validTeamId_callsServiceSuccessfully() {
        UUID teamId = TestDataFactory.TEAM_ID_1;

        teamFacade.removeManager(teamId);

        verify(teamService).removeManager(teamId);
    }

    @Test
    void removeManager_teamNotFound_propagatesException() {
        UUID teamId = TestDataFactory.TEAM_ID_1;

        doThrow(new ResourceNotFoundException("Team not found")).when(teamService)
                .removeManager(teamId);

        assertThatThrownBy(() -> teamFacade.removeManager(teamId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Team not found");
    }

    @Test
    void assignPlayer_validInput_callsServiceSuccessfully() {
        UUID teamId = TestDataFactory.TEAM_ID_1;
        UUID playerId = TestDataFactory.PLAYER_ID;

        teamFacade.assignPlayer(teamId, playerId);

        verify(teamService).assignPlayer(teamId, playerId);
    }

    @Test
    void assignPlayer_serviceThrowsConflict_propagatesException() {
        UUID teamId = TestDataFactory.TEAM_ID_1;
        UUID playerId = TestDataFactory.PLAYER_ID;

        doThrow(new ConflictException("Player already assigned")).when(teamService)
                .assignPlayer(teamId, playerId);

        assertThatThrownBy(() -> teamFacade.assignPlayer(teamId, playerId))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("Player already assigned");
    }

    @Test
    void removePlayer_validInput_callsServiceSuccessfully() {
        UUID teamId = TestDataFactory.TEAM_ID_1;
        UUID playerId = TestDataFactory.PLAYER_ID;

        teamFacade.removePlayer(teamId, playerId);

        verify(teamService).removePlayer(teamId, playerId);
    }

    @Test
    void removePlayer_serviceThrowsResourceNotFound_propagatesException() {
        UUID teamId = TestDataFactory.TEAM_ID_1;
        UUID playerId = TestDataFactory.PLAYER_ID;

        doThrow(new ResourceNotFoundException("Player not found")).when(teamService)
                .removePlayer(teamId, playerId);

        assertThatThrownBy(() -> teamFacade.removePlayer(teamId, playerId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Player not found");
    }

    @Test
    void transferPlayer_validInput_callsServiceSuccessfully() {
        UUID fromTeamId = TestDataFactory.TEAM_ID_1;
        UUID toTeamId = TestDataFactory.TEAM_ID_2;
        UUID playerId = TestDataFactory.PLAYER_ID;

        teamFacade.transferPlayer(fromTeamId, toTeamId, playerId);

        verify(teamService).transferPlayer(fromTeamId, toTeamId, playerId);
    }

    @Test
    void transferPlayer_sameSourceAndDestination_propagatesConflict() {
        UUID sameTeamId = TestDataFactory.TEAM_ID_1;
        UUID playerId = TestDataFactory.PLAYER_ID;

        doThrow(new ConflictException("Cannot transfer to same team")).when(teamService)
                .transferPlayer(sameTeamId, sameTeamId, playerId);

        assertThatThrownBy(() -> teamFacade.transferPlayer(sameTeamId, sameTeamId, playerId))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("Cannot transfer to same team");
    }

    @Test
    void createLeague_validInput_returnsDto() {
        EuropeChampionsLeagueDto inputDto = TestDataFactory.createLeagueDto();
        EuropeChampionsLeague entity = TestDataFactory.createLeagueEntity();
        EuropeChampionsLeagueDto outputDto = TestDataFactory.createLeagueDto();

        when(leagueMapper.toEntity(inputDto)).thenReturn(entity);
        when(teamService.createLeague(entity)).thenReturn(entity);
        when(leagueMapper.toDto(entity)).thenReturn(outputDto);

        EuropeChampionsLeagueDto result = teamFacade.createLeague(inputDto);

        assertThat(result).isEqualTo(outputDto);
    }

    @Test
    void createLeague_serviceThrowsConflict_propagatesException() {
        EuropeChampionsLeagueDto inputDto = TestDataFactory.createLeagueDto();
        EuropeChampionsLeague entity = TestDataFactory.createLeagueEntity();

        when(leagueMapper.toEntity(inputDto)).thenReturn(entity);
        when(teamService.createLeague(entity)).thenThrow(new ConflictException("League already exists"));

        assertThatThrownBy(() -> teamFacade.createLeague(inputDto))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("League already exists");
    }

    @Test
    void updateLeague_validInput_returnsUpdatedDto() {
        UUID id = TestDataFactory.LEAGUE_ID;
        EuropeChampionsLeagueDto inputDto = TestDataFactory.createLeagueDto();
        EuropeChampionsLeague entity = TestDataFactory.createLeagueEntity();

        when(leagueMapper.toEntity(inputDto)).thenReturn(entity);
        when(teamService.updateLeague(id, entity)).thenReturn(entity);
        when(leagueMapper.toDto(entity)).thenReturn(inputDto);

        EuropeChampionsLeagueDto result = teamFacade.updateLeague(id, inputDto);

        assertThat(result).isEqualTo(inputDto);
    }

    @Test
    void updateLeague_serviceThrowsConflict_propagatesException() {
        UUID id = TestDataFactory.LEAGUE_ID;
        EuropeChampionsLeagueDto inputDto = TestDataFactory.createLeagueDto();
        EuropeChampionsLeague entity = TestDataFactory.createLeagueEntity();

        when(leagueMapper.toEntity(inputDto)).thenReturn(entity);
        when(teamService.updateLeague(id, entity)).thenThrow(new ConflictException("Duplicate name"));

        assertThatThrownBy(() -> teamFacade.updateLeague(id, inputDto))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("Duplicate name");
    }

    @Test
    void findLeagueById_validId_returnsDto() {
        EuropeChampionsLeague entity = TestDataFactory.createLeagueEntity();
        EuropeChampionsLeagueDto dto = TestDataFactory.createLeagueDto();

        when(teamService.findLeagueById(entity.getId())).thenReturn(entity);
        when(leagueMapper.toDto(entity)).thenReturn(dto);

        EuropeChampionsLeagueDto result = teamFacade.findLeagueById(entity.getId());

        assertThat(result).isEqualTo(dto);
    }

    @Test
    void findAllLeagues_returnsListOfDtos() {
        EuropeChampionsLeague league = TestDataFactory.createLeagueEntity();
        EuropeChampionsLeagueDto dto = TestDataFactory.createLeagueDto();

        when(teamService.findAllLeagues()).thenReturn(List.of(league));
        when(leagueMapper.toDto(league)).thenReturn(dto);

        List<EuropeChampionsLeagueDto> result = teamFacade.findAllLeagues();

        assertThat(result).containsExactly(dto);
    }

    @Test
    void deleteLeague_validId_callsService() {
        UUID id = TestDataFactory.LEAGUE_ID;

        teamFacade.deleteLeague(id);

        verify(teamService).deleteLeague(id);
    }

    @Test
    void deleteLeague_serviceThrowsNotFound_propagatesException() {
        UUID id = TestDataFactory.LEAGUE_ID;

        doThrow(new ResourceNotFoundException("League not found")).when(teamService)
                .deleteLeague(id);

        assertThatThrownBy(() -> teamFacade.deleteLeague(id))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("League not found");
    }

    @Test
    void findAll_returnsListOfSimpleDtos() {
        Team team = TestDataFactory.createTeamEntityOne();
        TeamSimpleResponseDto dto = TestDataFactory.createTeamSimpleDtoOne();

        when(teamService.findAll()).thenReturn(List.of(team));
        when(teamMapper.toSimpleDto(team)).thenReturn(dto);

        List<TeamSimpleResponseDto> result = teamFacade.findAll();

        assertThat(result).containsExactly(dto);
    }

    @Test
    void findAvailableTeams_returnsListOfSimpleDtos() {
        Team team = TestDataFactory.createTeamEntityTwo();
        TeamSimpleResponseDto dto = TestDataFactory.createTeamSimpleDtoOne();

        when(teamService.findAvailableTeams()).thenReturn(List.of(team));
        when(teamMapper.toSimpleDto(team)).thenReturn(dto);

        List<TeamSimpleResponseDto> result = teamFacade.findAvailableTeams();

        assertThat(result).containsExactly(dto);
    }

    @Test
    void findByLeagueId_returnsListOfSimpleDtos() {
        UUID leagueId = TestDataFactory.LEAGUE_ID;
        Team team = TestDataFactory.createTeamEntityOne();
        TeamSimpleResponseDto dto = TestDataFactory.createTeamSimpleDtoOne();

        when(teamService.findByLeagueId(leagueId)).thenReturn(List.of(team));
        when(teamMapper.toSimpleDto(team)).thenReturn(dto);

        List<TeamSimpleResponseDto> result = teamFacade.findByLeagueId(leagueId);

        assertThat(result).containsExactly(dto);
    }

    @Test
    void assignTeamToLeague_callsServiceCorrectly() {
        UUID teamId = TestDataFactory.TEAM_ID_1;
        UUID leagueId = TestDataFactory.LEAGUE_ID;

        teamFacade.assignTeamToLeague(teamId, leagueId);

        verify(teamService).assignTeamToLeague(teamId, leagueId);
    }

    @Test
    void getPlayerIdsFromTeam_returnsListOfUuids() {
        UUID teamId = TestDataFactory.TEAM_ID_1;
        UUID playerId = TestDataFactory.PLAYER_ID;

        when(teamService.getPlayerIdsFromTeam(teamId)).thenReturn(List.of(playerId));

        List<UUID> result = teamFacade.getPlayerIdsFromTeam(teamId);

        assertThat(result).containsExactly(playerId);
    }

    @Test
    void getTeamRosterWithStats_returnsDto() {
        UUID teamId = TestDataFactory.TEAM_ID_1;
        TeamPlayersStatsResponseDto dto = new TeamPlayersStatsResponseDto();
        dto.setTeamId(teamId);
        dto.setPlayers(List.of());

        when(teamService.getTeamRosterWithStats(teamId)).thenReturn(dto);

        TeamPlayersStatsResponseDto result = teamFacade.getTeamRosterWithStats(teamId);

        assertThat(result.getTeamId()).isEqualTo(teamId);
        assertThat(result.getPlayers()).isEmpty();
    }
}