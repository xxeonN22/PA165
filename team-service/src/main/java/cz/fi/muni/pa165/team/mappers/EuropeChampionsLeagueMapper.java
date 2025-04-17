package cz.fi.muni.pa165.team.mappers;

import cz.fi.muni.pa165.api.teamService.EuropeChampionsLeagueDto;
import cz.fi.muni.pa165.api.teamService.LeagueWithoutTeamsDto;
import cz.fi.muni.pa165.data.model.EuropeChampionsLeague;
import cz.fi.muni.pa165.team.api.dto.UpsertLeagueRequestDto;
import org.mapstruct.Mapper;

/**
 * MapStruct mapper for converting between {@link EuropeChampionsLeague} entities and various DTOs.
 */
@Mapper(componentModel = "spring", uses = {TeamSimpleResponseMapper.class})
public interface EuropeChampionsLeagueMapper {

    /**
     * Converts a {@link EuropeChampionsLeague} entity to a full {@link EuropeChampionsLeagueDto}.
     *
     * @param league the league entity to convert
     * @return the corresponding full DTO
     */
    EuropeChampionsLeagueDto toDto(EuropeChampionsLeague league);

    /**
     * Converts a full {@link EuropeChampionsLeagueDto} to a {@link EuropeChampionsLeague} entity.
     *
     * @param dto the full DTO containing league data
     * @return the corresponding league entity
     */
    EuropeChampionsLeague toEntity(EuropeChampionsLeagueDto dto);

    /**
     * Converts an {@link UpsertLeagueRequestDto} to a {@link EuropeChampionsLeague} entity.
     * Typically used for updating an existing league.
     *
     * @param dto the DTO containing updated league fields
     * @return the corresponding league entity with updated data
     */
    EuropeChampionsLeague toEntity(UpsertLeagueRequestDto dto);

    /**
     * Converts a {@link EuropeChampionsLeague} entity to a simplified {@link LeagueWithoutTeamsDto}.
     * This version excludes the list of teams for lightweight representations.
     *
     * @param league the league entity
     * @return the short version DTO without team data
     */
    LeagueWithoutTeamsDto toShortDto(EuropeChampionsLeague league);

    /**
     * Converts a simplified {@link LeagueWithoutTeamsDto} to a {@link EuropeChampionsLeague} entity.
     *
     * @param dto the short version DTO
     * @return the corresponding league entity
     */
    EuropeChampionsLeague toEntity(LeagueWithoutTeamsDto dto);
}

