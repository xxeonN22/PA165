package cz.fi.muni.pa165.player.rest;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import cz.fi.muni.pa165.api.commonDto.ApiResponseDto;
import cz.fi.muni.pa165.api.playerService.PlayerResponseDto;
import cz.fi.muni.pa165.api.playerService.UpsertPlayerRequestDto;
import cz.fi.muni.pa165.player.util.TestDataFactory;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class PlayerControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void create_validRequest_returnsCreated() throws Exception {
        UpsertPlayerRequestDto requestDto = TestDataFactory.createPlayerRequestDto();
        String json = objectMapper.writeValueAsString(requestDto);

        mockMvc.perform(post("/players")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("Player created successfully"));
    }

    @Test
    void getPlayer_existingPlayer_returnsPlayer() throws Exception {
        Long playerId = createPlayer("Connor", "McDavid");

        mockMvc.perform(get("/players/{playerId}", playerId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.firstName").value("Connor"))
                .andExpect(jsonPath("$.data.lastName").value("McDavid"));
    }

    @Test
    void getPlayer_notExisting_returnsNotFound() throws Exception {
        mockMvc.perform(get("/players/{playerId}", 9999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Player with ID 9999 not found."));
    }

    @Test
    void update_existingPlayer_returnsUpdatedPlayer() throws Exception {
        Long playerId = createPlayer("Connor", "McDavid");

        UpsertPlayerRequestDto updateDto = TestDataFactory.createPlayerRequestDto();
        updateDto.setFirstName("Leon");
        updateDto.setLastName("Draisaitl");

        String updateJson = objectMapper.writeValueAsString(updateDto);

        mockMvc.perform(put("/players/{playerId}", playerId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.firstName").value("Leon"))
                .andExpect(jsonPath("$.data.lastName").value("Draisaitl"));
    }

    @Test
    void update_nonExistingPlayer_returnsNotFound() throws Exception {
        UpsertPlayerRequestDto updateDto = TestDataFactory.createPlayerRequestDto();
        String json = objectMapper.writeValueAsString(updateDto);

        mockMvc.perform(put("/players/{playerId}", 9999L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Player with ID 9999 not found."));
    }

    @Test
    void delete_existingPlayer_returnsNoContent() throws Exception {
        Long playerId = createPlayer("Connor", "McDavid");

        mockMvc.perform(delete("/players/{playerId}", playerId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/players/{playerId}", playerId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Player with ID " + playerId + " not found."));
    }

    @Test
    void delete_nonExistingPlayer_returnsNotFound() throws Exception {
        mockMvc.perform(delete("/players/{playerId}", 9999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Player with ID 9999 was not found."));
    }

    @Test
    void getAllPlayers_returnsList() throws Exception {
        createPlayer("Connor", "McDavid");
        createPlayer("Leon", "Draisaitl");

        String response = mockMvc.perform(get("/players"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        ApiResponseDto<List<PlayerResponseDto>> players = objectMapper.readValue(response, new TypeReference<>() {
        });
        assertThat(players.getData()).hasSizeGreaterThanOrEqualTo(2);
    }

    @Test
    void create_invalidRequest_returnsBadRequest() throws Exception {
        UpsertPlayerRequestDto invalidDto = new UpsertPlayerRequestDto();
        String json = objectMapper.writeValueAsString(invalidDto);

        mockMvc.perform(post("/players")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors").isArray());
    }

    private Long createPlayer(String firstName, String lastName) throws Exception {
        UpsertPlayerRequestDto dto = TestDataFactory.createPlayerRequestDto();
        dto.setFirstName(firstName);
        dto.setLastName(lastName);

        String json = objectMapper.writeValueAsString(dto);

        String response = mockMvc.perform(post("/players")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        ApiResponseDto<PlayerResponseDto> created = objectMapper.readValue(response, new TypeReference<>() {});
        return created.getData().getId();
    }
}