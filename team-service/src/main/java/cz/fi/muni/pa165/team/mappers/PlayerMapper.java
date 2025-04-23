package cz.fi.muni.pa165.team.mappers;

import cz.fi.muni.pa165.api.playerService.PlayerResponseDto;
import cz.fi.muni.pa165.api.playerService.UpsertPlayerRequestDto;
import cz.fi.muni.pa165.api.teamService.PlayerShortDto;
import cz.fi.muni.pa165.data.model.Player;
import cz.fi.muni.pa165.team.api.dto.AssignPlayerTeamRequestDto;
import org.mapstruct.Mapper;

/**
 * MapStruct mapper for converting between {@link Player} entities and various DTOs.
 * Uses {@link TeamSimpleResponseMapper} for mapping nested team-related fields.
 */
@Mapper(componentModel = "spring", uses = {TeamSimpleResponseMapper.class})
public interface PlayerMapper {

    /**
     * Converts a {@link Player} entity to a {@link PlayerResponseDto}.
     *
     * @param player the player entity to convert
     * @return the corresponding PlayerResponseDto
     */
    PlayerResponseDto toDto(Player player);

    /**
     * Converts a {@link PlayerResponseDto} to a {@link Player} entity.
     * Useful when reconstructing the player model from a response DTO.
     *
     * @param dto the player response DTO
     * @return the corresponding Player entity
     */
    Player toEntity(PlayerResponseDto dto);

    /**
     * Converts a {@link PlayerResponseDto} to a {@link AssignPlayerTeamRequestDto}.
     * Useful when forwarding player data for updates or service-to-service communication.
     *
     * @param dto the player response DTO
     * @return the corresponding PlayerRequestDto
     */
    AssignPlayerTeamRequestDto toRequestDto(PlayerResponseDto dto);

    /**
     * Converts a {@link PlayerResponseDto} to a {@link PlayerShortDto}.
     * This is useful when only brief information about the player is needed.
     *
     * @param player the full player response DTO
     * @return a short version of the player DTO
     */
    PlayerShortDto toShortDto(PlayerResponseDto player);

    /**
     * Converts a {@link PlayerResponseDto} to an {@link UpsertPlayerRequestDto}.
     * Used when updating a player via the Player Service API.
     *
     * @param player the player response DTO
     * @return the corresponding UpsertPlayerRequestDto
     */
    UpsertPlayerRequestDto toUpsertDto(PlayerResponseDto player);
}