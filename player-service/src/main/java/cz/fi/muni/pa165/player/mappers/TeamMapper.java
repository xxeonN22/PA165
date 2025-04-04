package cz.fi.muni.pa165.player.mappers;

import cz.fi.muni.pa165.api.teamService.TeamDto;
import cz.fi.muni.pa165.data.model.Team;
import org.mapstruct.Mapper;

/**
 * MapStruct mapper for converting {@link Team} entities to {@link TeamDto}.
 * Utilizes nested mappers for players, managers, and league information.
 */
@Mapper(componentModel = "spring", uses = {
        PlayerMapper.class,
        ManagerMapper.class,
        EuropeChampionsLeagueMapper.class
})
public interface TeamMapper {

    /**
     * Converts a {@link Team} entity to a {@link TeamDto}.
     *
     * @param team the team entity to convert
     * @return the corresponding TeamDto
     */
    TeamDto toDto(Team team);
}