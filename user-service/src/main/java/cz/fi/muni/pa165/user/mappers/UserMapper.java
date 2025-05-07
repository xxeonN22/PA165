package cz.fi.muni.pa165.user.mappers;

import cz.fi.muni.pa165.api.userService.UserResponseDto;
import cz.fi.muni.pa165.user.api.dto.UserUpdateRequestDto;
import cz.fi.muni.pa165.user.data.User;
import org.mapstruct.Mapper;

/**
 * MapStruct mapper for converting between User entities and DTOs.
 */
@Mapper(componentModel = "spring")
public interface UserMapper {

    /**
     * Converts a {@link User} entity to a {@link UserResponseDto}.
     *
     * @param user the user entity to convert
     * @return the corresponding UserResponseDto
     */
    UserResponseDto toDto(User user);

    /**
     * Converts an {@link UserUpdateRequestDto} to a {@link User} entity.
     *
     * @param dto the user update request data
     * @return the corresponding User entity with updated fields
     */
    User toEntity(UserUpdateRequestDto dto);
}