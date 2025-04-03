package cz.fi.muni.pa165.finance.mappers;

import cz.fi.muni.pa165.finance.api.dto.BudgetDto;
import cz.fi.muni.pa165.finance.data.model.Budget;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface BudgetMapper {

    BudgetDto toDto(Budget budget);

    Budget toEntity(BudgetDto budgetDto);
}
