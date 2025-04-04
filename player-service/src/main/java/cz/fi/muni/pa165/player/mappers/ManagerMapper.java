package cz.fi.muni.pa165.player.mappers;

import cz.fi.muni.pa165.api.teamService.ManagerDto;
import cz.fi.muni.pa165.data.model.Manager;
import org.mapstruct.Mapper;

/**
 * MapStruct mapper for converting {@link Manager} entities to {@link ManagerDto}.
 * Uses {@link TeamSimpleResponseMapper} for nested team mapping if applicable.
 */
@Mapper(componentModel = "spring", uses = {TeamSimpleResponseMapper.class})
public interface ManagerMapper {

    /**
     * Converts a {@link Manager} entity to a {@link ManagerDto}.
     *
     * @param user the manager entity to convert
     * @return the corresponding ManagerDto
     */
    ManagerDto toDto(Manager user);
}