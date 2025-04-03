package cz.fi.muni.pa165.game.mappers;

import cz.fi.muni.pa165.api.gameService.MatchResultDto;
import cz.fi.muni.pa165.game.data.model.GameMatchResult;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface GameMatchResultMapper {

    MatchResultDto toMatchResultDto(GameMatchResult gameMatchResult);
}
