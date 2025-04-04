package cz.fi.muni.pa165.finance.facade;

import cz.fi.muni.pa165.api.financeService.TransferFundsDto;
import cz.fi.muni.pa165.finance.api.dto.BudgetRequestDto;
import cz.fi.muni.pa165.finance.api.dto.BudgetResponseDto;
import cz.fi.muni.pa165.finance.api.dto.UpdateBudgetRequestDto;
import cz.fi.muni.pa165.finance.data.model.Budget;
import cz.fi.muni.pa165.finance.mappers.BudgetMapper;
import cz.fi.muni.pa165.finance.service.BudgetService;
import cz.fi.muni.pa165.finance.util.BudgetTestDataFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

public class BudgetFacadeImplTest {

    private BudgetService budgetService;
    private BudgetMapper budgetMapper;
    private BudgetFacadeImpl budgetFacade;

    @BeforeEach
    void setUp() {
        this.budgetService = mock(BudgetService.class);
        this.budgetMapper = mock(BudgetMapper.class);
        this.budgetFacade = new BudgetFacadeImpl(budgetService, budgetMapper);
    }

    @Test
    void create_validRequest_budgetCreated() {
        BudgetRequestDto requestDto = BudgetTestDataFactory.createBudgetRequestDto();
        Budget budgetEntity = BudgetTestDataFactory.createBudget();
        BudgetResponseDto responseDto = BudgetTestDataFactory.createBudgetResponseDto();

        when(budgetMapper.toEntity(requestDto)).thenReturn(budgetEntity);
        when(budgetService.create(budgetEntity)).thenReturn(budgetEntity);
        when(budgetMapper.toBudgetResponseDto(budgetEntity)).thenReturn(responseDto);

        BudgetResponseDto result = budgetFacade.create(requestDto);

        assertThat(result).isEqualTo(responseDto);
        verify(budgetService).create(budgetEntity);
    }

    @Test
    void update_existingId_budgetUpdated() {
        UUID id = UUID.randomUUID();
        UpdateBudgetRequestDto updateDto = BudgetTestDataFactory.createUpdateBudgetRequestDto();
        Budget updatedBudget = BudgetTestDataFactory.createBudget();
        BudgetResponseDto responseDto = BudgetTestDataFactory.createBudgetResponseDto();

        when(budgetMapper.toEntity(updateDto)).thenReturn(updatedBudget);
        when(budgetService.update(id, updatedBudget)).thenReturn(updatedBudget);
        when(budgetMapper.toBudgetResponseDto(updatedBudget)).thenReturn(responseDto);

        BudgetResponseDto result = budgetFacade.update(id, updateDto);

        assertThat(result).isEqualTo(responseDto);
        verify(budgetService).update(id, updatedBudget);
    }

    @Test
    void findById_existingId_returnsBudget() {
        UUID id = UUID.randomUUID();
        Budget budget = BudgetTestDataFactory.createBudget();
        BudgetResponseDto responseDto = BudgetTestDataFactory.createBudgetResponseDto();

        when(budgetService.findById(id)).thenReturn(budget);
        when(budgetMapper.toBudgetResponseDto(budget)).thenReturn(responseDto);

        BudgetResponseDto result = budgetFacade.findById(id);

        assertThat(result).isEqualTo(responseDto);
    }

    @Test
    void findByTeamId_existingTeam_returnsBudget() {
        UUID teamId = UUID.randomUUID();
        Budget budget = BudgetTestDataFactory.createBudget();
        BudgetResponseDto responseDto = BudgetTestDataFactory.createBudgetResponseDto();

        when(budgetService.findByTeamId(teamId)).thenReturn(budget);
        when(budgetMapper.toBudgetResponseDto(budget)).thenReturn(responseDto);

        BudgetResponseDto result = budgetFacade.findByTeamId(teamId);

        assertThat(result).isEqualTo(responseDto);
    }

    @Test
    void findAll_multipleBudgets_returnsList() {
        List<Budget> budgets = List.of(BudgetTestDataFactory.createBudget());
        List<BudgetResponseDto> responseDtos = List.of(BudgetTestDataFactory.createBudgetResponseDto());

        when(budgetService.findAll()).thenReturn(budgets);
        when(budgetMapper.toBudgetResponseDto(budgets.get(0))).thenReturn(responseDtos.get(0));

        List<BudgetResponseDto> result = budgetFacade.findAll();

        assertThat(result).isEqualTo(responseDtos);
    }

    @Test
    void delete_existingId_success() {
        UUID id = UUID.randomUUID();

        budgetFacade.delete(id);

        verify(budgetService).delete(id);
    }

    @Test
    void deduct_validRequest_budgetDeducted() {
        UUID teamId = UUID.randomUUID();
        UpdateBudgetRequestDto dto = BudgetTestDataFactory.createUpdateBudgetRequestDto();
        Budget updated = BudgetTestDataFactory.createBudget();
        BudgetResponseDto responseDto = BudgetTestDataFactory.createBudgetResponseDto();

        when(budgetService.deduct(teamId, dto)).thenReturn(updated);
        when(budgetMapper.toBudgetResponseDto(updated)).thenReturn(responseDto);

        BudgetResponseDto result = budgetFacade.deduct(teamId, dto);

        assertThat(result).isEqualTo(responseDto);
    }

    @Test
    void add_validRequest_budgetAdded() {
        UUID teamId = UUID.randomUUID();
        UpdateBudgetRequestDto dto = BudgetTestDataFactory.createUpdateBudgetRequestDto();
        Budget updated = BudgetTestDataFactory.createBudget();
        BudgetResponseDto responseDto = BudgetTestDataFactory.createBudgetResponseDto();

        when(budgetService.add(teamId, dto)).thenReturn(updated);
        when(budgetMapper.toBudgetResponseDto(updated)).thenReturn(responseDto);

        BudgetResponseDto result = budgetFacade.add(teamId, dto);

        assertThat(result).isEqualTo(responseDto);
    }

    @Test
    void transferFunds_validRequest_success() {
        TransferFundsDto dto = BudgetTestDataFactory.createTransferFundsDto();

        budgetFacade.transferFunds(dto);

        verify(budgetService).transferFunds(dto);
    }
}