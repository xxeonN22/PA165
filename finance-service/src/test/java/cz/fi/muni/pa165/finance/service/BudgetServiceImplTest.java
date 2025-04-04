package cz.fi.muni.pa165.finance.service;

import cz.fi.muni.pa165.finance.data.model.Budget;
import cz.fi.muni.pa165.finance.data.repository.BudgetRepository;
import cz.fi.muni.pa165.finance.exceptions.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BudgetServiceImplTest {

    @Mock
    private BudgetRepository budgetRepository;

    @InjectMocks
    private BudgetServiceImpl budgetService;

    private UUID teamId;
    private Budget budget;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        teamId = UUID.randomUUID();
        budget = new Budget(teamId, BigDecimal.valueOf(100000));
    }

    @Test
    void updateBudget_existingBudget_updatesAndReturns() {
        when(budgetRepository.findById(teamId)).thenReturn(Optional.of(budget));

        Budget updated = budgetService.updateBudget(teamId, BigDecimal.valueOf(120000));

        assertEquals(BigDecimal.valueOf(120000), updated.getAmount());
        verify(budgetRepository).updateBudget(teamId, BigDecimal.valueOf(120000));
    }

    @Test
    void updateBudget_nonExistingBudget_throwsException() {
        when(budgetRepository.findById(teamId)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () ->
                budgetService.updateBudget(teamId, BigDecimal.valueOf(120000)));
    }

    @Test
    void getBudgetById_existingBudget_returnsBudget() {
        when(budgetRepository.findById(teamId)).thenReturn(Optional.of(budget));

        Budget result = budgetService.getBudgetById(teamId);

        assertEquals(budget, result);
    }

    @Test
    void getBudgetById_nonExistingBudget_throwsException() {
        when(budgetRepository.findById(teamId)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () ->
                budgetService.getBudgetById(teamId));
    }

    @Test
    void deductFunds_sufficientBalance_deductsCorrectly() {
        when(budgetRepository.findById(teamId)).thenReturn(Optional.of(budget));

        budgetService.deductFunds(teamId, BigDecimal.valueOf(20000));

        assertEquals(BigDecimal.valueOf(80000), budget.getAmount());
        verify(budgetRepository).updateBudget(teamId, BigDecimal.valueOf(80000));
    }

    @Test
    void deductFunds_insufficientBalance_throwsException() {
        when(budgetRepository.findById(teamId)).thenReturn(Optional.of(budget));

        assertThrows(IllegalStateException.class, () ->
                budgetService.deductFunds(teamId, BigDecimal.valueOf(200000)));

        verify(budgetRepository, never()).updateBudget(any(), any());
    }

    @Test
    void addFunds_validAmount_addsCorrectly() {
        when(budgetRepository.findById(teamId)).thenReturn(Optional.of(budget));

        budgetService.addFunds(teamId, BigDecimal.valueOf(50000));

        assertEquals(BigDecimal.valueOf(150000), budget.getAmount());
        verify(budgetRepository).updateBudget(teamId, BigDecimal.valueOf(150000));
    }

    @Test
    void transferFunds_validAmount_transfersCorrectly() {
        UUID toId = UUID.randomUUID();
        Budget toBudget = new Budget(toId, BigDecimal.valueOf(30000));

        when(budgetRepository.findById(teamId)).thenReturn(Optional.of(budget));
        when(budgetRepository.findById(toId)).thenReturn(Optional.of(toBudget));

        budgetService.transferFunds(teamId, toId, BigDecimal.valueOf(20000));

        assertEquals(BigDecimal.valueOf(80000), budget.getAmount());
        assertEquals(BigDecimal.valueOf(50000), toBudget.getAmount());
        verify(budgetRepository).updateBudget(teamId, BigDecimal.valueOf(80000));
        verify(budgetRepository).updateBudget(toId, BigDecimal.valueOf(50000));
    }
}