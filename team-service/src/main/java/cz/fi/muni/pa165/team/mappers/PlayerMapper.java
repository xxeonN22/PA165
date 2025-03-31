package cz.fi.muni.pa165.team.mappers;

import cz.fi.muni.pa165.api.playerService.PlayerResponseDto;
import cz.fi.muni.pa165.api.playerService.PlayerWithStatsOnlyResponseDto;
import cz.fi.muni.pa165.data.model.Player;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring", uses = {TeamSimpleResponseMapper.class})
public interface PlayerMapper {

    PlayerResponseDto toDto(Player player);

    Player toEntity(PlayerResponseDto dto);

    PlayerWithStatsOnlyResponseDto toStatsOnlyResponseDto(Player player);

    List<PlayerResponseDto> toDtoList(List<Player> players);
}