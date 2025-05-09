package cz.fi.muni.pa165.player.rest;

import com.fasterxml.jackson.core.type.TypeReference;
import cz.fi.muni.pa165.api.commonDto.ApiResponseDto;
import cz.fi.muni.pa165.api.playerService.PlayerResponseDto;
import cz.fi.muni.pa165.api.teamService.PlayerShortDto;
import cz.fi.muni.pa165.api.playerService.UpsertPlayerRequestDto;
import cz.fi.muni.pa165.player.facade.PlayerFacade;
import cz.fi.muni.pa165.player.util.ObjectConverter;
import cz.fi.muni.pa165.player.util.TestDataFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = PlayerController.class)
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc(addFilters = false)
class PlayerControllerWebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PlayerFacade playerFacade;

    private final Long playerId = TestDataFactory.DEFAULT_PLAYER_ID;

    @Test
    void create_validRequest_returnsCreatedPlayer() throws Exception {
        UpsertPlayerRequestDto requestDto = TestDataFactory.createPlayerRequestDto();
        PlayerShortDto shortDto = TestDataFactory.createDefaultPlayerShortDto();

        Mockito.when(playerFacade.create(Mockito.any())).thenReturn(shortDto);

        String requestJson = ObjectConverter.convertObjectToJson(requestDto);

        MvcResult result = mockMvc.perform(post("/players")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isCreated())
                .andReturn();

        String json = result.getResponse().getContentAsString();

        ApiResponseDto<PlayerShortDto> response = ObjectConverter.convertJsonToObject(json, new TypeReference<>() {});

        assertThat(response.getData()).usingRecursiveComparison().isEqualTo(shortDto);
    }

    @Test
    void update_validRequest_returnsUpdatedPlayer() throws Exception {
        UpsertPlayerRequestDto requestDto = TestDataFactory.createPlayerRequestDto();
        PlayerResponseDto responseDto = TestDataFactory.createPlayerResponseDto();

        Mockito.when(playerFacade.update(eq(playerId), Mockito.any())).thenReturn(responseDto);

        String requestJson = ObjectConverter.convertObjectToJson(requestDto);

        MvcResult result = mockMvc.perform(put("/players/{id}", playerId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isOk())
                .andReturn();

        String json = result.getResponse().getContentAsString();
        ApiResponseDto<PlayerResponseDto> response = ObjectConverter.convertJsonToObject(json, new TypeReference<>() {});

        assertThat(response.getData()).usingRecursiveComparison().isEqualTo(responseDto);
    }

    @Test
    void delete_validId_returnsNoContent() throws Exception {
        mockMvc.perform(delete("/players/{id}", playerId)).andExpect(status().isNoContent());

        Mockito.verify(playerFacade, times(1)).delete(playerId);
    }

    @Test
    void getById_validId_returnsPlayer() throws Exception {
        PlayerResponseDto responseDto = TestDataFactory.createPlayerResponseDto();

        Mockito.when(playerFacade.findById(playerId)).thenReturn(responseDto);

        MvcResult result = mockMvc.perform(get("/players/{id}", playerId)).andExpect(status().isOk()).andReturn();

        String json = result.getResponse().getContentAsString();
        ApiResponseDto<PlayerResponseDto> response = ObjectConverter.convertJsonToObject(json, new TypeReference<>() {});

        assertThat(response.getData()).usingRecursiveComparison().isEqualTo(responseDto);

    }

    @Test
    void getAll_playersExist_returnsList() throws Exception {
        List<PlayerResponseDto> players = List.of(TestDataFactory.createPlayerResponseDto(), TestDataFactory.createPlayerResponseDto());

        Mockito.when(playerFacade.findAll()).thenReturn(players);

        MvcResult result = mockMvc.perform(get("/players")).andExpect(status().isOk()).andReturn();

        String json = result.getResponse().getContentAsString();
        ApiResponseDto<List<PlayerResponseDto>> response = ObjectConverter.convertJsonToObject(json, new TypeReference<>() {});

        assertThat(response.getData()).usingRecursiveComparison().isEqualTo(players);
    }

    @Test
    void getByTeam_playersExist_returnsList() throws Exception {
        Long teamId = TestDataFactory.DEFAULT_TEAM_ID;
        List<PlayerResponseDto> players = List.of(TestDataFactory.createPlayerResponseDto());

        Mockito.when(playerFacade.findByTeamId(teamId)).thenReturn(players);

        MvcResult result = mockMvc.perform(get("/players/team/{teamId}", teamId)).andExpect(status().isOk()).andReturn();

        String json = result.getResponse().getContentAsString();

        ApiResponseDto<List<PlayerResponseDto>> response = ObjectConverter.convertJsonToObject(json, new TypeReference<>() {});

        assertThat(response.getData()).usingRecursiveComparison().isEqualTo(players);
    }

    @Test
    void getFreeAgents_returnsList() throws Exception {
        List<PlayerResponseDto> players = List.of(TestDataFactory.createPlayerResponseDto());

        Mockito.when(playerFacade.findFreeAgents()).thenReturn(players);

        MvcResult result = mockMvc.perform(get("/players/free-agents")).andExpect(status().isOk()).andReturn();

        String json = result.getResponse().getContentAsString();
        ApiResponseDto<List<PlayerResponseDto>> response = ObjectConverter.convertJsonToObject(json, new TypeReference<>() {});

        assertThat(response.getData()).usingRecursiveComparison().isEqualTo(players);
    }
}