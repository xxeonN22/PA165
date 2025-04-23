package cz.fi.muni.pa165.finance.mappers;

import cz.fi.muni.pa165.finance.data.model.Transaction;
import cz.fi.muni.pa165.finance.api.dto.TransactionRequestDto;
import org.mapstruct.Mapper;
import cz.fi.muni.pa165.api.financeService.TransactionDto;

/**
 * MapStruct mapper for converting between {@link Transaction} entities and their DTO representations.
 */
@Mapper(componentModel = "spring")
public interface TransactionMapper {

    /**
     * Converts a {@link Transaction} entity to a {@link TransactionDto}.
     *
     * @param transaction the transaction entity
     * @return the corresponding transaction DTO
     */
    TransactionDto toDto(Transaction transaction);

    /**
     * Converts a {@link TransactionRequestDto} to a {@link Transaction} entity.
     * Typically used when creating a new transaction.
     *
     * @param dto the transaction request DTO
     * @return the corresponding transaction entity
     */
    Transaction toEntity(TransactionRequestDto dto);
}