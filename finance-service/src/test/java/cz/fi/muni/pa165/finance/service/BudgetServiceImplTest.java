package cz.fi.muni.pa165.finance.service;

import cz.fi.muni.pa165.api.financeService.TransferFundsDto;
import cz.fi.muni.pa165.exceptions.ResourceNotFoundException;
import cz.fi.muni.pa165.finance.api.dto.UpdateBudgetRequestDto;
import cz.fi.muni.pa165.finance.data.model.Budget;
import cz.fi.muni.pa165.finance.data.model.Transaction;
import cz.fi.muni.pa165.finance.data.repository.BudgetRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


import java.util.List;
import java.util.Optional;
import java.util.UUID;

@ExtendWith(MockitoExtension.class)
public class BudgetServiceImplTest {

    @Mock
    private BudgetRepository budgetRepository;

    @Mock
    private TransactionService transactionService;

    @Mock
    private TeamServiceClient teamService;

    @InjectMocks
    private BudgetServiceImpl budgetService;

    private Budget budget;
    private UUID budgetId;
    private UUID teamId;

    @BeforeEach
    void setUp() {
        teamId = UUID.randomUUID();
        budgetId = UUID.randomUUID();
        budget = Budget.builder()
                .id(budgetId)
                .teamId(teamId)
                .amount(1_000_000f)
                .build();
    }

    @Test
    void create_validBudget_returnsBudgetWithGeneratedId() {
        Budget created = budgetService.create(Budget.builder().teamId(teamId).amount(1_000_000f).build());

        assertThat(created.getId()).isNotNull();
        verify(budgetRepository).save(any(Budget.class));
    }

    @Test
    void update_existingBudget_success() {
        Budget updated = Budget.builder().teamId(teamId).amount(1_500_000f).build();

        when(budgetRepository.findById(budgetId)).thenReturn(Optional.of(budget));

        Budget result = budgetService.update(budgetId, updated);

        assertThat(result.getAmount()).isEqualTo(1_500_000f);
        verify(budgetRepository).save(updated);
    }

    @Test
    void update_nonexistentBudget_throwsException() {
        when(budgetRepository.findById(budgetId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> budgetService.update(budgetId, budget))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void findById_existingBudget_success() {
        when(budgetRepository.findById(budgetId)).thenReturn(Optional.of(budget));

        Budget result = budgetService.findById(budgetId);

        assertThat(result).isEqualTo(budget);
    }

    @Test
    void findById_notFound_throwsException() {
        when(budgetRepository.findById(budgetId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> budgetService.findById(budgetId))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void findByTeamId_success() {
        when(budgetRepository.findByTeamId(teamId)).thenReturn(Optional.of(budget));

        Budget result = budgetService.findByTeamId(teamId);

        assertThat(result).isEqualTo(budget);
    }

    @Test
    void findByTeamId_notFound_throwsException() {
        when(budgetRepository.findByTeamId(teamId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> budgetService.findByTeamId(teamId))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void findAll_returnsAllBudgets() {
        List<Budget> budgets = List.of(budget);
        when(budgetRepository.findAll()).thenReturn(budgets);

        List<Budget> result = budgetService.findAll();

        assertThat(result).hasSize(1);
    }

    @Test
    void delete_existingBudget_success() {
        when(budgetRepository.findById(budgetId)).thenReturn(Optional.of(budget));

        budgetService.delete(budgetId);

        verify(budgetRepository).delete(budgetId);
    }

    @Test
    void delete_nonexistentBudget_throwsException() {
        when(budgetRepository.findById(budgetId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> budgetService.delete(budgetId))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void deduct_validAmount_success() {
        when(budgetRepository.findByTeamId(teamId)).thenReturn(Optional.of(budget));

        Budget result = budgetService.deduct(teamId, new UpdateBudgetRequestDto(200_000f));

        assertThat(result.getAmount()).isEqualTo(800_000f);
        verify(transactionService).create(any(Transaction.class));
    }

    @Test
    void deduct_insufficientFunds_throwsException() {
        when(budgetRepository.findByTeamId(teamId)).thenReturn(Optional.of(budget));

        assertThatThrownBy(() -> budgetService.deduct(teamId, new UpdateBudgetRequestDto(2_000_000f)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Insufficient funds for deduction.");
    }

    @Test
    void add_validAmount_success() {
        when(budgetRepository.findByTeamId(teamId)).thenReturn(Optional.of(budget));

        Budget result = budgetService.add(teamId, new UpdateBudgetRequestDto(500_000f));

        assertThat(result.getAmount()).isEqualTo(1_500_000f);
        verify(transactionService).create(any(Transaction.class));
    }

    @Test
    void transferFunds_success() {
        UUID fromId = UUID.randomUUID();
        UUID toId = UUID.randomUUID();
        Budget fromBudget = Budget.builder().id(UUID.randomUUID()).teamId(fromId).amount(1_000_000f).build();
        Budget toBudget = Budget.builder().id(UUID.randomUUID()).teamId(toId).amount(500_000f).build();

        when(budgetRepository.findByTeamId(fromId)).thenReturn(Optional.of(fromBudget));
        when(budgetRepository.findByTeamId(toId)).thenReturn(Optional.of(toBudget));

        TransferFundsDto dto = TransferFundsDto.builder()
                .fromTeamId(fromId)
                .toTeamId(toId)
                .amount(250_000f)
                .build();

        budgetService.transferFunds(dto);

        assertThat(fromBudget.getAmount()).isEqualTo(750_000f);
        assertThat(toBudget.getAmount()).isEqualTo(750_000f);
        verify(transactionService).create(any(Transaction.class));
    }

    @Test
    void transferFunds_insufficientFunds_throwsException() {
        UUID fromId = UUID.randomUUID();
        UUID toId = UUID.randomUUID();
        Budget fromBudget = Budget.builder().teamId(fromId).amount(100_000f).build();
        Budget toBudget = Budget.builder().teamId(toId).amount(100_000f).build();

        when(budgetRepository.findByTeamId(fromId)).thenReturn(Optional.of(fromBudget));
        when(budgetRepository.findByTeamId(toId)).thenReturn(Optional.of(toBudget));

        TransferFundsDto dto = TransferFundsDto.builder()
                .fromTeamId(fromId)
                .toTeamId(toId)
                .amount(250_000f)
                .build();

        assertThatThrownBy(() -> budgetService.transferFunds(dto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Insufficient funds in source team.");
    }
}