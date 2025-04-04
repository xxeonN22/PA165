package cz.fi.muni.pa165.player.mappers;

import cz.fi.muni.pa165.api.playerService.PlayerResponseDto;
import cz.fi.muni.pa165.data.model.Player;
import cz.fi.muni.pa165.player.api.dto.UpsertPlayerRequestDto;
import org.mapstruct.Mapper;

/**
 * MapStruct mapper for converting between {@link Player} entities and their DTO representations.
 * Uses {@link TeamSimpleResponseMapper} for nested team mappings.
 */
@Mapper(componentModel = "spring", uses = { TeamSimpleResponseMapper.class })
public interface PlayerMapper {

    /**
     * Converts a {@link UpsertPlayerRequestDto} to a {@link Player} model entity.
     *
     * @param dto the player request DTO
     * @return the corresponding Player entity
     */
    Player toModel(UpsertPlayerRequestDto dto);

    /**
     * Converts a {@link Player} entity to a {@link PlayerResponseDto}.
     *
     * @param player the player entity
     * @return the corresponding PlayerResponseDto
     */
    PlayerResponseDto toDto(Player player);
}