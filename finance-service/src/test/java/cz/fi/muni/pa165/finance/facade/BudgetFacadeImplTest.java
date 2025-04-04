package cz.fi.muni.pa165.finance.facade;

import cz.fi.muni.pa165.finance.api.dto.BudgetDto;
import cz.fi.muni.pa165.finance.mappers.BudgetMapper;
import cz.fi.muni.pa165.finance.data.model.Budget;
import cz.fi.muni.pa165.finance.service.BudgetService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class BudgetFacadeImplTest {

    @Mock
    private BudgetService budgetService;

    @Mock
    private BudgetMapper budgetMapper;

    @InjectMocks
    private BudgetFacadeImpl budgetFacade;

    private UUID teamId;
    private Budget budget;
    private BudgetDto budgetDto;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        teamId = UUID.randomUUID();
        budget = new Budget(teamId, BigDecimal.valueOf(100000));
        budgetDto = new BudgetDto();
        budgetDto.setTeamId(teamId);
        budgetDto.setAmount(BigDecimal.valueOf(100000));
    }

    @Test
    void getBudget_validTeamId_returnsMappedDto() {
        when(budgetService.getBudgetById(teamId)).thenReturn(budget);
        when(budgetMapper.toDto(budget)).thenReturn(budgetDto);

        BudgetDto result = budgetFacade.getBudget(teamId);

        assertEquals(budgetDto, result);
        verify(budgetService).getBudgetById(teamId);
        verify(budgetMapper).toDto(budget);
    }

    @Test
    void updateBudget_validBudget_returnsUpdatedDto() {
        BigDecimal newAmount = BigDecimal.valueOf(150000);
        Budget updatedBudget = new Budget(teamId, newAmount);
        BudgetDto updatedDto = new BudgetDto();
        updatedDto.setTeamId(teamId);
        updatedDto.setAmount(newAmount);

        when(budgetService.updateBudget(teamId, newAmount)).thenReturn(updatedBudget);
        when(budgetMapper.toDto(updatedBudget)).thenReturn(updatedDto);

        BudgetDto result = budgetFacade.updateBudget(teamId, newAmount);

        assertEquals(updatedDto, result);
        verify(budgetService).updateBudget(teamId, newAmount);
        verify(budgetMapper).toDto(updatedBudget);
    }

    @Test
    void deductFunds_validPrice_callsServiceMethod() {
        BigDecimal price = BigDecimal.valueOf(20000);

        budgetFacade.deductFunds(teamId, price);

        verify(budgetService).deductFunds(teamId, price);
    }

    @Test
    void addFunds_validAmount_callsServiceMethod() {
        BigDecimal saleAmount = BigDecimal.valueOf(50000);

        budgetFacade.addFunds(teamId, saleAmount);

        verify(budgetService).addFunds(teamId, saleAmount);
    }

    @Test
    void transferFunds_validInputs_callsServiceMethod() {
        UUID toTeamId = UUID.randomUUID();
        BigDecimal transferAmount = BigDecimal.valueOf(30000);

        budgetFacade.transferFunds(teamId, toTeamId, transferAmount);

        verify(budgetService).transferFunds(teamId, toTeamId, transferAmount);
    }
}