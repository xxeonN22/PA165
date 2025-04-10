package cz.fi.muni.pa165.player.rest;

import com.fasterxml.jackson.core.type.TypeReference;
import cz.fi.muni.pa165.api.commonDto.ApiResponseDto;
import cz.fi.muni.pa165.api.playerService.PlayerResponseDto;
import cz.fi.muni.pa165.player.api.dto.UpsertPlayerRequestDto;
import cz.fi.muni.pa165.player.facade.PlayerFacade;
import cz.fi.muni.pa165.player.util.ObjectConverter;
import cz.fi.muni.pa165.player.util.TestDataFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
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
class PlayerControllerWebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PlayerFacade playerFacade;

    @Test
    void create_validRequest_returnsCreatedPlayer() throws Exception {
        UpsertPlayerRequestDto requestDto = TestDataFactory.createPlayerRequestDto();
        PlayerResponseDto responseDto = TestDataFactory.createPlayerResponseDto();

        Mockito.when(playerFacade.create(Mockito.any())).thenReturn(responseDto);

        String requestJson = ObjectConverter.convertObjectToJson(requestDto);

        MvcResult result = mockMvc.perform(post("/players")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isCreated())
                .andReturn();

        String json = result.getResponse().getContentAsString();
        ApiResponseDto<PlayerResponseDto> response = ObjectConverter.convertJsonToObject(json, new TypeReference<>() {
        });
        assertThat(response.getData())
                .usingRecursiveComparison()
                .isEqualTo(responseDto);

    }

    @Test
    void update_validRequest_returnsUpdatedPlayer() throws Exception {
        Long id = TestDataFactory.DEFAULT_PLAYER_ID;
        UpsertPlayerRequestDto requestDto = TestDataFactory.createPlayerRequestDto();
        PlayerResponseDto responseDto = TestDataFactory.createPlayerResponseDto();

        Mockito.when(playerFacade.update(eq(id), Mockito.any())).thenReturn(responseDto);

        String requestJson = ObjectConverter.convertObjectToJson(requestDto);

        MvcResult result = mockMvc.perform(put("/players/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isOk())
                .andReturn();

        String json = result.getResponse().getContentAsString();
        ApiResponseDto<PlayerResponseDto> response = ObjectConverter.convertJsonToObject(json, new TypeReference<>() {
        });
        assertThat(response.getData())
                .usingRecursiveComparison()
                .isEqualTo(responseDto);

    }

    @Test
    void delete_validId_returnsNoContent() throws Exception {
        Long id = TestDataFactory.DEFAULT_PLAYER_ID;

        mockMvc.perform(delete("/players/{id}", id))
                .andExpect(status().isNoContent());

        Mockito.verify(playerFacade, times(1)).delete(id);
    }

    @Test
    void getById_validId_returnsPlayer() throws Exception {
        Long id = TestDataFactory.DEFAULT_PLAYER_ID;
        PlayerResponseDto responseDto = TestDataFactory.createPlayerResponseDto();

        Mockito.when(playerFacade.findById(id)).thenReturn(responseDto);

        MvcResult result = mockMvc.perform(get("/players/{id}", id))
                .andExpect(status().isOk())
                .andReturn();

        String json = result.getResponse().getContentAsString();
        ApiResponseDto<PlayerResponseDto> response = ObjectConverter.convertJsonToObject(json, new TypeReference<>() {
        });
        assertThat(response.getData())
                .usingRecursiveComparison()
                .isEqualTo(responseDto);

    }

    @Test
    void getAll_playersExist_returnsList() throws Exception {
        List<PlayerResponseDto> players = List.of(
                TestDataFactory.createPlayerResponseDto(),
                TestDataFactory.createPlayerResponseDto().toBuilder()
                        .id(100L)
                        .firstName("Leon")
                        .lastName("Draisaitl")
                        .build()
        );

        Mockito.when(playerFacade.findAll()).thenReturn(players);

        MvcResult result = mockMvc.perform(get("/players"))
                .andExpect(status().isOk())
                .andReturn();

        String json = result.getResponse().getContentAsString();
        ApiResponseDto<List<PlayerResponseDto>> response = ObjectConverter.convertJsonToObject(json, new TypeReference<>() {
        });
        assertThat(response.getData())
                .usingRecursiveComparison()
                .isEqualTo(players);
    }

    @Test
    void getByTeam_playersExist_returnsList() throws Exception {
        Long teamId = TestDataFactory.DEFAULT_TEAM_ID;
        List<PlayerResponseDto> players = List.of(TestDataFactory.createPlayerResponseDto());

        Mockito.when(playerFacade.findByTeamId(teamId)).thenReturn(players);

        MvcResult result = mockMvc.perform(get("/players/team/{teamId}", teamId))
                .andExpect(status().isOk())
                .andReturn();

        String json = result.getResponse().getContentAsString();
        ApiResponseDto<List<PlayerResponseDto>> response = ObjectConverter.convertJsonToObject(json, new TypeReference<>() {
        });
        assertThat(response.getData())
                .usingRecursiveComparison()
                .isEqualTo(players);
    }

    @Test
    void getFreeAgents_returnsList() throws Exception {
        List<PlayerResponseDto> players = List.of(TestDataFactory.createPlayerResponseDto());

        Mockito.when(playerFacade.findFreeAgents()).thenReturn(players);

        MvcResult result = mockMvc.perform(get("/players/free-agents"))
                .andExpect(status().isOk())
                .andReturn();

        String json = result.getResponse().getContentAsString();
        ApiResponseDto<List<PlayerResponseDto>> response = ObjectConverter.convertJsonToObject(json, new TypeReference<>() {
        });
        assertThat(response.getData())
                .usingRecursiveComparison()
                .isEqualTo(players);
    }
}