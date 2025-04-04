package cz.fi.muni.pa165.game.mappers;

import cz.fi.muni.pa165.game.api.dto.GameDetailResponseDto;
import cz.fi.muni.pa165.game.api.dto.ResultDto;
import cz.fi.muni.pa165.game.data.model.Game;
import cz.fi.muni.pa165.game.data.model.Result;
import org.mapstruct.Mapper;

/**
 * MapStruct mapper for converting between {@link Game}, {@link Result}, and their DTO representations.
 * Provides mapping to both summary and detailed views of a game.
 */
@Mapper(componentModel = "spring")
public interface GameMapper {

    /**
     * Converts a {@link Result} entity to a {@link ResultDto}.
     *
     * @param result the result entity
     * @return the corresponding ResultDto
     */
    ResultDto toDto(Result result);

    /**
     * Converts a {@link ResultDto} to a {@link Result} entity.
     *
     * @param dto the result DTO
     * @return the corresponding Result entity
     */
    Result toEntity(ResultDto dto);

    /**
     * Converts a {@link Game} entity to a {@link GameDetailResponseDto}.
     * Typically used to display brief information about a game.
     *
     * @param game the game entity
     * @return the summary DTO of the game
     */
    GameDetailResponseDto toSummaryDto(Game game);

    /**
     * Converts a {@link Game} entity to a {@link GameDetailResponseDto}.
     * Used when full game details are required.
     *
     * @param game the game entity
     * @return the detailed DTO of the game
     */
    GameDetailResponseDto toDetailDto(Game game);
}