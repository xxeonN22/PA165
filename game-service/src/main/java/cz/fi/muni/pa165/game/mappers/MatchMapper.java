package cz.fi.muni.pa165.game.mappers;

import cz.fi.muni.pa165.api.gameService.MatchWithResultDto;
import cz.fi.muni.pa165.api.gameService.MatchDto;
import cz.fi.muni.pa165.api.gameService.MatchResultDto;
import cz.fi.muni.pa165.api.gameService.ScheduleMatchRequestDto;
import cz.fi.muni.pa165.game.data.model.Match;
import cz.fi.muni.pa165.game.data.model.MatchResult;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface MatchMapper {

    Match toMatch(ScheduleMatchRequestDto request);

    MatchDto toMatchDto(Match match);

    MatchWithResultDto toMatchWithResultDto(Match match);

    MatchResultDto toMatchResultDto(MatchResult matchResult);

}
