package cz.fi.muni.pa165.api.gameService;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MatchWithResultDto extends MatchDto {

    private MatchResultDto result;
}
