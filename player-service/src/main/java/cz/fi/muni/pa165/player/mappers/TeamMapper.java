package cz.fi.muni.pa165.player.mappers;

import cz.fi.muni.pa165.api.teamService.TeamDto;
import cz.fi.muni.pa165.player.data.model.Team;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = {
        PlayerMapper.class,
        ManagerMapper.class,
        EuropeChampionsLeagueMapper.class
})
public interface TeamMapper {

    TeamDto toDto(Team team);

    Team toEntity(TeamDto dto);
}