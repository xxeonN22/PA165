package cz.fi.muni.pa165.game.mappers;

import cz.fi.muni.pa165.api.gameService.MatchWithResultDto;
import cz.fi.muni.pa165.api.gameService.MatchDto;
import cz.fi.muni.pa165.api.gameService.ScheduleMatchRequestDto;
import cz.fi.muni.pa165.game.data.model.Match;

import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = {GameMatchResultMapper.class})
public interface GameMatchMapper {

    Match toMatch(ScheduleMatchRequestDto request);

    MatchDto toMatchDto(Match match);

    @org.mapstruct.Mapping(target = "result", source = "gameMatchResult")
    MatchWithResultDto toMatchWithResultDto(Match match);

}
