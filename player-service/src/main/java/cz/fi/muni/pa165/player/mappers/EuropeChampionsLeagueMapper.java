package cz.fi.muni.pa165.player.mappers;

import cz.fi.muni.pa165.api.teamService.EuropeChampionsLeagueDto;
import cz.fi.muni.pa165.player.data.model.EuropeChampionsLeague;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring", uses = {TeamSimpleResponseMapper.class})
public interface EuropeChampionsLeagueMapper {

    EuropeChampionsLeagueDto toDto(EuropeChampionsLeague league);

    EuropeChampionsLeague toEntity(EuropeChampionsLeagueDto dto);

    List<EuropeChampionsLeagueDto> toDtoList(List<EuropeChampionsLeague> leagues);
}