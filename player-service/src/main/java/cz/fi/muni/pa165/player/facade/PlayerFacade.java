package cz.fi.muni.pa165.player.facade;

import cz.fi.muni.pa165.api.playerService.PlayerResponseDto;
import cz.fi.muni.pa165.player.api.dto.PlayerRequestDto;

import java.util.List;
import java.util.UUID;

public interface PlayerFacade {

    PlayerResponseDto create(PlayerRequestDto dto);

    PlayerResponseDto update(UUID id, PlayerRequestDto dto);

    PlayerResponseDto findById(UUID id);

    List<PlayerResponseDto> findAll();

    void delete(UUID id);

    List<PlayerResponseDto> findByTeamId(UUID teamId);

    List<PlayerResponseDto> findFreeAgents();
}