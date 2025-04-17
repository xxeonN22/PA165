package cz.fi.muni.pa165.team.mappers;

import cz.fi.muni.pa165.api.teamService.ManagerDto;
import cz.fi.muni.pa165.api.teamService.ManagerShortDto;
import cz.fi.muni.pa165.api.userService.UserResponseDto;
import cz.fi.muni.pa165.data.model.Manager;
import org.mapstruct.Mapper;

/**
 * MapStruct mapper for converting between {@link Manager} entities and DTOs.
 * Uses {@link TeamSimpleResponseMapper} for nested mappings where applicable.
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

    /**
     * Converts a {@link UserResponseDto} to a {@link Manager} entity.
     * This is useful when promoting a user to a manager role.
     *
     * @param user the user response DTO
     * @return the corresponding Manager entity
     */
    Manager toEntity(UserResponseDto user);

    /**
     * Converts a {@link UserResponseDto} to a {@link ManagerShortDto} dto.
     *
     * @param user the user response DTO
     * @return the corresponding ManagerShortDto DTO
     */
    ManagerShortDto toShortDto(UserResponseDto user);
}