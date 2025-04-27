package cz.fi.muni.pa165.finance.mappers;

import cz.fi.muni.pa165.api.financeService.BudgetRequestDto;
import cz.fi.muni.pa165.api.financeService.BudgetResponseDto;
import cz.fi.muni.pa165.api.financeService.UpdateBudgetRequestDto;
import cz.fi.muni.pa165.data.messaging.TeamBudgetMessageDto;
import cz.fi.muni.pa165.finance.data.model.Budget;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * MapStruct mapper for converting between {@link Budget} entities and their DTO representations.
 */
@Mapper(componentModel = "spring")
public interface BudgetMapper {

    /**
     * Converts a {@link Budget} entity to a {@link BudgetResponseDto}.
     *
     * @param budget the budget entity
     * @return the corresponding response DTO
     */
    @Mapping(source = "id", target = "budgetId")
    BudgetResponseDto toBudgetResponseDto(Budget budget);

    /**
     * Converts a {@link BudgetRequestDto} to a {@link Budget} entity.
     * Typically used when creating a new budget.
     *
     * @param dto the request DTO
     * @return the corresponding budget entity
     */
    Budget toEntity(BudgetRequestDto dto);

    /**
     * Converts an {@link UpdateBudgetRequestDto} to a {@link Budget} entity.
     * Typically used when updating an existing budget.
     *
     * @param dto the update request DTO
     * @return the corresponding budget entity
     */
    Budget toEntity(UpdateBudgetRequestDto dto);

    /**
     * Converts a {@link TeamBudgetMessageDto} to a {@link Budget} entity.
     * Used when receiving a budget creation message, mapping the {@code initialBudgetAmount} field to {@code amount}.
     *
     * @param messageDto the incoming team budget message DTO
     * @return the corresponding budget entity
     */
    @Mapping(target = "amount", source = "initialBudgetAmount")
    Budget toEntity(TeamBudgetMessageDto messageDto);
}