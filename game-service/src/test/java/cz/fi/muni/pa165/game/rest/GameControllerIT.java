package cz.fi.muni.pa165.game.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import cz.fi.muni.pa165.api.commonDto.ApiResponseDto;
import cz.fi.muni.pa165.api.teamService.BaseTeamDto;
import cz.fi.muni.pa165.api.teamService.EuropeChampionsLeagueDto;
import cz.fi.muni.pa165.api.teamService.TeamWithLeagueAndManagerDto;
import cz.fi.muni.pa165.game.api.dto.ScheduleMatchRequestDto;
import cz.fi.muni.pa165.game.api.dto.ScheduleRequestDto;
import cz.fi.muni.pa165.game.api.dto.ScheduleResponseDto;
import cz.fi.muni.pa165.game.data.model.Game;
import cz.fi.muni.pa165.game.data.repository.GameRepository;
import cz.fi.muni.pa165.game.service.TeamServiceClient;
import cz.fi.muni.pa165.game.util.ObjectConverter;
import cz.fi.muni.pa165.game.util.TestDataFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;
import security.TestSecurityConfig;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@Import(TestSecurityConfig.class)
class GameControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;
    
    @Autowired
    private GameRepository gameRepository;
    
    @MockitoBean
    private TeamServiceClient teamServiceClient;
    
    private Long leagueId;
    private int seasonYear;
    
    @BeforeEach
    void setUp() {
        gameRepository.deleteAll();
        
        leagueId = TestDataFactory.LEAGUE_ID;
        seasonYear = LocalDateTime.now().getYear();
        
        EuropeChampionsLeagueDto leagueDto = new EuropeChampionsLeagueDto();
        leagueDto.setId(leagueId);
        leagueDto.setName("Test League");
        leagueDto.setCountry("Test Country");
        
        List<TeamWithLeagueAndManagerDto> teams = new ArrayList<>();
        
        for (int i = 1; i <= 4; i++) {
            TeamWithLeagueAndManagerDto teamWithLeague = new TeamWithLeagueAndManagerDto();
            BaseTeamDto baseTeam = new BaseTeamDto();
            baseTeam.setId((long) i);
            baseTeam.setName("Test Team " + i);
            baseTeam.setBudget(BigDecimal.valueOf(1000000.0));
            teamWithLeague.setTeam(baseTeam);
            teams.add(teamWithLeague);
        }
        
        when(teamServiceClient.getLeagueById(anyLong()))
                .thenReturn(ApiResponseDto.ok("League found", leagueDto));
        
        when(teamServiceClient.getTeamsByLeague(anyLong()))
                .thenReturn(ApiResponseDto.ok("Teams found", teams));
    }
    
    @Test
    void generateSchedule_validRequest_returnGeneratedSchedule() throws Exception {
        ScheduleRequestDto requestDto = ScheduleRequestDto.builder()
                .leagueId(leagueId)
                .seasonYear(seasonYear)
                .build();
        
        MvcResult result = mockMvc.perform(post("/games/schedules")
                        .header(HttpHeaders.AUTHORIZATION, cz.fi.muni.pa165.game.TestDataFactory.JWT_TEST_1_SCOPE)
                .contentType(MediaType.APPLICATION_JSON)
                .content(ObjectConverter.convertObjectToJson(requestDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.statusCode").value("201"))
                .andExpect(jsonPath("$.message").value("Schedule generated"))
                .andExpect(jsonPath("$.data").exists())
                .andExpect(jsonPath("$.data.games").isArray())
                .andReturn();
        
        String responseContent = result.getResponse().getContentAsString();
        ApiResponseDto<ScheduleResponseDto> response = objectMapper.readValue(
                responseContent,
                objectMapper.getTypeFactory().constructParametricType(ApiResponseDto.class, ScheduleResponseDto.class)
        );
        
        assertThat(response.getData()).isNotNull();
        assertThat(response.getData().getGames()).isNotNull();
        assertThat(response.getData().getLeague()).isNotNull();
        assertThat(response.getData().getLeague().getId()).isEqualTo(leagueId);
        assertThat(response.getData().getSeasonYear()).isEqualTo(seasonYear);
        
        List<Game> savedGames = gameRepository.findAll();
        assertThat(savedGames).isNotEmpty();
        
        int expectedGames = 6;
        assertThat(savedGames).hasSize(expectedGames);
        
        for (Game game : savedGames) {
            assertThat(game.getLeagueId()).isEqualTo(leagueId);
            assertThat(game.getSeasonYear()).isEqualTo(seasonYear);
        }
    }
    
    @Test
    void generateSchedule_invalidLeagueId_returnsBadRequest() throws Exception {
        when(teamServiceClient.getLeagueById(-1L))
                .thenReturn(ApiResponseDto.fail("League not found", 404));
        
        ScheduleRequestDto requestDto = ScheduleRequestDto.builder()
                .leagueId(-1L)
                .seasonYear(seasonYear)
                .build();
        
        mockMvc.perform(post("/games/schedules")
                        .header(HttpHeaders.AUTHORIZATION, cz.fi.muni.pa165.game.TestDataFactory.JWT_TEST_1_SCOPE)
                .contentType(MediaType.APPLICATION_JSON)
                .content(ObjectConverter.convertObjectToJson(requestDto)))
                .andExpect(status().isNotFound())
                .andReturn();
        
        List<Game> savedGames = gameRepository.findAll();
        assertThat(savedGames).isEmpty();
    }
    
    @Test
    void generateSchedule_invalidSeasonYear_returnsBadRequest() throws Exception {
        ScheduleRequestDto requestDto = ScheduleRequestDto.builder()
                .leagueId(leagueId)
                .seasonYear(1800)
                .build();
        
        mockMvc.perform(post("/games/schedules")
                        .header(HttpHeaders.AUTHORIZATION, cz.fi.muni.pa165.game.TestDataFactory.JWT_TEST_1_SCOPE)
                .contentType(MediaType.APPLICATION_JSON)
                .content(ObjectConverter.convertObjectToJson(requestDto)))
                .andExpect(status().isBadRequest())
                .andReturn();
        
        List<Game> savedGames = gameRepository.findAll();
        assertThat(savedGames).isEmpty();
    }

    @Test
    void scheduleGame_validRequest_returnsCreatedGameWithTeamIds() throws Exception {
        ScheduleMatchRequestDto requestDto = ScheduleMatchRequestDto.builder()
                .firstTeamId(1L)
                .secondTeamId(2L)
                .scheduledTime(LocalDateTime.now().plusDays(1))
                .leagueId(1L)
                .seasonYear(seasonYear)
                .build();

        MvcResult result = mockMvc.perform(post("/games")
                        .header(HttpHeaders.AUTHORIZATION, cz.fi.muni.pa165.game.TestDataFactory.JWT_TEST_1_SCOPE)
                .contentType(MediaType.APPLICATION_JSON)
                .content(ObjectConverter.convertObjectToJson(requestDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.statusCode").value("201"))
                .andExpect(jsonPath("$.message").value("Match scheduled"))
                .andExpect(jsonPath("$.data").exists())
                .andExpect(jsonPath("$.data.firstTeamId").value(1L))
                .andExpect(jsonPath("$.data.secondTeamId").value(2L))
                .andExpect(jsonPath("$.data.leagueId").value(1L))
                .andReturn();
    }
} 