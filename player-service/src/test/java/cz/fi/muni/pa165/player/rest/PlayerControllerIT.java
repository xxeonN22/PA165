package cz.fi.muni.pa165.player.rest;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import cz.fi.muni.pa165.api.commonDto.ApiResponseDto;
import cz.fi.muni.pa165.api.playerService.PlayerResponseDto;
import cz.fi.muni.pa165.player.data.Player;
import cz.fi.muni.pa165.api.playerService.UpsertPlayerRequestDto;
import cz.fi.muni.pa165.player.data.repository.PlayerRepository;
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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class PlayerControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private PlayerRepository playerRepository;

    @Test
    void create_validRequest_returnsCreated() throws Exception {
        UpsertPlayerRequestDto requestDto = TestDataFactory.createPlayerRequestDto();
        String json = objectMapper.writeValueAsString(requestDto);

        mockMvc.perform(post("/players")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("Player created successfully"))
                .andExpect(jsonPath("$.data.firstName").value("Connor"));
    }

    @Test
    void getPlayer_existingPlayer_returnsPlayer() throws Exception {
        Player saved = playerRepository.save(TestDataFactory.createPlayerEntity());

        mockMvc.perform(get("/players/{playerId}", saved.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.firstName").value("Connor"));
    }

    @Test
    void getPlayer_notExisting_returnsNotFound() throws Exception {
        mockMvc.perform(get("/players/{playerId}", 9999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Player with ID 9999 not found."));
    }

    @Test
    void update_existingPlayer_returnsUpdatedPlayer() throws Exception {
        Player saved = playerRepository.save(TestDataFactory.createPlayerEntity());

        UpsertPlayerRequestDto updateDto = TestDataFactory.createPlayerRequestDto();
        updateDto.setFirstName("Leon");
        updateDto.setLastName("Draisaitl");

        String updateJson = objectMapper.writeValueAsString(updateDto);

        mockMvc.perform(put("/players/{playerId}", saved.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.firstName").value("Leon"));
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
        Player saved = playerRepository.save(TestDataFactory.createPlayerEntity());

        mockMvc.perform(delete("/players/{playerId}", saved.getId()))
                .andExpect(status().isNoContent());

        assertThat(playerRepository.findById(saved.getId())).isEmpty();
    }

    @Test
    void delete_nonExistingPlayer_returnsNotFound() throws Exception {
        mockMvc.perform(delete("/players/{playerId}", 9999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Player with ID 9999 not found."));
    }

    @Test
    void getAllPlayers_returnsList() throws Exception {
        playerRepository.save(TestDataFactory.createPlayerEntity());
        playerRepository.save(TestDataFactory.createPlayerEntity());

        String response = mockMvc.perform(get("/players"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        ApiResponseDto<List<PlayerResponseDto>> players = objectMapper.readValue(response, new TypeReference<>() {});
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
}