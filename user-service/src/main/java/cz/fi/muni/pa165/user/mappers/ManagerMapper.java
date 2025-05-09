package cz.fi.muni.pa165.user.mappers;

import cz.fi.muni.pa165.api.userService.ManagerResponseDto;
import cz.fi.muni.pa165.user.data.Manager;
import org.mapstruct.Mapper;

/**
 * MapStruct mapper for converting between User entities and DTOs.
 */
@Mapper(componentModel = "spring")
public interface ManagerMapper {

    /**
     * Converts a {@link Manager} entity to a {@link ManagerResponseDto}.
     *
     * @param user the user entity to convert
     * @return the corresponding UserResponseDto
     */
    ManagerResponseDto toDto(Manager user);
}