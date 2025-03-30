package cz.fi.muni.pa165.team.mappers;

import cz.fi.muni.pa165.team.api.dto.PlayerDto;
import cz.fi.muni.pa165.team.api.dto.PlayerWithStatsOnlyResponseDto;
import cz.fi.muni.pa165.team.data.model.Player;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring", uses = {TeamSimpleResponseMapper.class})
public interface PlayerMapper {

    PlayerDto toDto(Player player);

    Player toEntity(PlayerDto dto);

    PlayerWithStatsOnlyResponseDto toStatsOnlyResponseDto(Player player);

    List<PlayerDto> toDtoList(List<Player> players);
}