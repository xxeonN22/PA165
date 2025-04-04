package cz.fi.muni.pa165.player.mappers;

import cz.fi.muni.pa165.api.teamService.EuropeChampionsLeagueDto;
import cz.fi.muni.pa165.data.model.EuropeChampionsLeague;
import org.mapstruct.Mapper;

/**
 * MapStruct mapper for converting {@link EuropeChampionsLeague} entities to DTOs.
 * Uses {@link TeamSimpleResponseMapper} for nested team mapping if needed.
 */
@Mapper(componentModel = "spring", uses = {TeamSimpleResponseMapper.class})
public interface EuropeChampionsLeagueMapper {

    /**
     * Converts a {@link EuropeChampionsLeague} entity to a {@link EuropeChampionsLeagueDto}.
     *
     * @param league the league entity to convert
     * @return the corresponding league DTO
     */
    EuropeChampionsLeagueDto toDto(EuropeChampionsLeague league);
}