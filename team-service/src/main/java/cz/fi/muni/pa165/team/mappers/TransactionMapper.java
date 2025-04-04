package cz.fi.muni.pa165.team.mappers;

import cz.fi.muni.pa165.api.financeService.TransactionDto;
import cz.fi.muni.pa165.data.model.Transaction;
import org.mapstruct.Mapper;

/**
 * MapStruct mapper for converting between {@link Transaction} entities and DTOs.
 * Uses {@link PlayerMapper} and {@link TeamMapper} for nested player and team mappings.
 */
@Mapper(componentModel = "spring", uses = {
        PlayerMapper.class,
        TeamMapper.class
})
public interface TransactionMapper {

    /**
     * Converts a {@link Transaction} entity to a {@link TransactionDto}.
     *
     * @param transaction the transaction entity
     * @return the corresponding TransactionDto
     */
    TransactionDto toDto(Transaction transaction);

    /**
     * Converts a {@link TransactionDto} to a {@link Transaction} entity.
     *
     * @param dto the transaction DTO
     * @return the corresponding Transaction entity
     */
    Transaction toEntity(TransactionDto dto);
}