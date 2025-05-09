package cz.fi.muni.pa165.team.mappers;

import cz.fi.muni.pa165.api.teamService.ManagerShortDto;
import cz.fi.muni.pa165.api.userService.ManagerResponseDto;
import org.mapstruct.Mapper;

/**
 * MapStruct mapper for converting between {@link ManagerShortDto} entities and DTOs.
 * Uses {@link TeamSimpleResponseMapper} for nested mappings where applicable.
 */
@Mapper(componentModel = "spring", uses = {TeamSimpleResponseMapper.class})
public interface ManagerMapper {


    /**
     * Converts a {@link ManagerResponseDto} to a {@link ManagerShortDto} dto.
     *
     * @param user the user response DTO
     * @return the corresponding ManagerShortDto DTO
     */
    ManagerShortDto toShortDto(ManagerResponseDto user);
}