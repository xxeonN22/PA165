package cz.fi.muni.pa165.player.mappers;

import cz.fi.muni.pa165.api.playerService.PlayerResponseDto;
import cz.fi.muni.pa165.player.api.dto.PlayerRequestDto;
import cz.fi.muni.pa165.player.data.model.Player;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = { cz.fi.muni.pa165.player.mappers.TeamSimpleResponseMapper.class })
public interface PlayerMapper {

    Player toModel(PlayerRequestDto dto);

    PlayerResponseDto toDto(Player player);
}