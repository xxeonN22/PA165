package cz.fi.muni.pa165.player.mappers;

import cz.fi.muni.pa165.api.playerService.PlayerResponseDto;
import cz.fi.muni.pa165.api.teamService.PlayerShortDto;
import cz.fi.muni.pa165.data.model.Player;
import cz.fi.muni.pa165.api.playerService.UpsertPlayerRequestDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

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
    @Mapping(target = "team.id", source = "teamId")
    @Mapping(target = "team.name", ignore = true)
    @Mapping(target = "team.budget", ignore = true)
    PlayerResponseDto toDto(Player player);

    PlayerShortDto toShortDto(Player player);
}