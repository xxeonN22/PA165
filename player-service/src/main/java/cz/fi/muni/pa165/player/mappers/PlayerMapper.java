package cz.fi.muni.pa165.player.mappers;

import cz.fi.muni.pa165.api.playerService.PlayerResponseDto;
import cz.fi.muni.pa165.data.model.Player;
import cz.fi.muni.pa165.player.api.dto.PlayerRequestDto;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = { cz.fi.muni.pa165.player.mappers.TeamSimpleResponseMapper.class })
public interface PlayerMapper {

    Player toModel(PlayerRequestDto dto);

    PlayerResponseDto toDto(Player player);
}