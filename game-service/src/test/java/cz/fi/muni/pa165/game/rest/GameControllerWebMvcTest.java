package cz.fi.muni.pa165.game.rest;

import cz.fi.muni.pa165.game.api.dto.*;
import cz.fi.muni.pa165.game.facade.GameFacade;
import cz.fi.muni.pa165.game.util.ObjectConverter;
import cz.fi.muni.pa165.game.util.TestDataFactory;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(GameController.class)
@AutoConfigureMockMvc(addFilters = false)
class GameControllerWebMvcTest {

    private final Long gameId = TestDataFactory.DEFAULT_GAME_ID;
    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private GameFacade gameFacade;

    @Test
    void getGameById_shouldReturnGame() throws Exception {
        GameDetailResponseDto dto = TestDataFactory.createGameDetailResponseDto();
        Mockito.when(gameFacade.findById(gameId)).thenReturn(dto);

        mockMvc.perform(get("/games/{gameId}", gameId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Game retrieved"))
                .andExpect(jsonPath("$.data.id").value(gameId.toString()));
    }

    @Test
    void getAllGames_shouldReturnList() throws Exception {
        Mockito.when(gameFacade.findAllSummaries()).thenReturn(List.of(TestDataFactory.createGameDetailResponseDto()));

        mockMvc.perform(get("/games"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("All games retrieved"))
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    void getGamesByLeagueAndSeason_shouldReturnFilteredList() throws Exception {
        Long leagueId = TestDataFactory.LEAGUE_ID;
        int year = 2025;

        Mockito.when(gameFacade.findGameSummariesByLeagueAndSeason(leagueId, year))
                .thenReturn(List.of(TestDataFactory.createGameDetailResponseDto()));

        mockMvc.perform(get("/games")
                        .param("leagueId", leagueId.toString())
                        .param("seasonYear", String.valueOf(year)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    void scheduleMatch_shouldCreateGame() throws Exception {
        ScheduleMatchRequestDto request = TestDataFactory.createScheduleMatchRequestDto();
        GameDetailResponseDto response = Mockito.mock(GameDetailResponseDto.class);
        Mockito.when(gameFacade.scheduleMatch(any())).thenReturn(response);

        mockMvc.perform(post("/games")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ObjectConverter.convertObjectToJson(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("Match scheduled"));
    }

    @Test
    void updateGameResult_shouldUpdateAndReturnGame() throws Exception {
        UpdateResultRequestDto request = TestDataFactory.createUpdateResultRequestDto();
        GameDetailResponseDto summary = Mockito.mock(GameDetailResponseDto.class);
        Mockito.when(gameFacade.updateGameResult(any(), any())).thenReturn(summary);

        mockMvc.perform(put("/games/{gameId}/result", gameId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ObjectConverter.convertObjectToJson(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Game result updated"));
    }

    @Test
    void deleteGame_shouldReturnNoContent() throws Exception {
        mockMvc.perform(delete("/games/{gameId}", gameId))
                .andExpect(status().isNoContent());

        verify(gameFacade).delete(gameId);
    }

    @Test
    void getMatchHistory_shouldReturnGames() throws Exception {
        Long teamId = TestDataFactory.FIRST_TEAM_ID;
        Mockito.when(gameFacade.findGameHistoryByTeamId(teamId))
                .thenReturn(List.of(TestDataFactory.createGameDetailResponseDto()));

        mockMvc.perform(get("/games/history")
                        .param("teamId", teamId.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Team match history retrieved"))
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    void generateSchedule_shouldReturnSchedule() throws Exception {
        ScheduleRequestDto request = TestDataFactory.createScheduleRequestDto();
        ScheduleResponseDto response = Mockito.mock(ScheduleResponseDto.class);
        Mockito.when(gameFacade.generateSchedule(any())).thenReturn(response);

        mockMvc.perform(post("/games/schedules")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ObjectConverter.convertObjectToJson(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("Schedule generated"));
    }

    @Test
    void simulateMatch_shouldReturnSimulatedGame() throws Exception {
        GameDetailResponseDto dto = TestDataFactory.createGameDetailResponseDto();
        Mockito.when(gameFacade.simulateMatch(gameId)).thenReturn(dto);

        mockMvc.perform(post("/games/{matchId}/simulation", gameId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Match simulated"));
    }

    @Test
    void getUpcomingMatches_withTeamId_shouldCallTeamVariant() throws Exception {
        RetrieveUpcomingMatchesRequestDto request = TestDataFactory.createRetrieveUpcomingMatchesRequestDto(TestDataFactory.FIRST_TEAM_ID);
        Mockito.when(gameFacade.getUpcomingMatchesForTeam(any())).thenReturn(List.of(TestDataFactory.createGameDetailResponseDto()));

        mockMvc.perform(post("/games/upcoming")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ObjectConverter.convertObjectToJson(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Upcoming matches retrieved"));
    }

    @Test
    void getUpcomingMatches_withoutTeamId_shouldCallLeagueVariant() throws Exception {
        RetrieveUpcomingMatchesRequestDto request = TestDataFactory.createRetrieveUpcomingMatchesRequestDto(null);
        Mockito.when(gameFacade.getUpcomingMatchesForLeague(any())).thenReturn(List.of(TestDataFactory.createGameDetailResponseDto()));

        mockMvc.perform(post("/games/upcoming")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ObjectConverter.convertObjectToJson(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Upcoming matches retrieved"));
    }
}