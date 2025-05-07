package cz.fi.muni.pa165.player.mappers;

import cz.fi.muni.pa165.api.playerService.PlayerResponseDto;
import cz.fi.muni.pa165.api.teamService.PlayerShortDto;
import cz.fi.muni.pa165.player.data.Player;
import cz.fi.muni.pa165.api.playerService.UpsertPlayerRequestDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * MapStruct mapper for converting between {@link Player} entities and their DTO representations.
 */
@Mapper(componentModel = "spring")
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
    @Mapping(target = "team.id", source = "teamId")
    PlayerResponseDto toDto(Player player);

    /**
     * Converts a {@link Player} entity to a {@link PlayerShortDto},
     * which is a lightweight representation containing only selected fields.
     *
     * @param player the player entity
     * @return the corresponding PlayerShortDto
     */
    PlayerShortDto toShortDto(Player player);
}