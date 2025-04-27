package cz.fi.muni.pa165.finance.service;

import cz.fi.muni.pa165.api.financeService.TransferFundsDto;
import cz.fi.muni.pa165.api.financeService.UpdateBudgetRequestDto;
import cz.fi.muni.pa165.exceptions.InvalidOperationException;
import cz.fi.muni.pa165.exceptions.ResourceNotFoundException;
import cz.fi.muni.pa165.finance.data.model.Budget;
import cz.fi.muni.pa165.finance.data.model.Transaction;
import cz.fi.muni.pa165.finance.data.repository.BudgetRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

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
    private Long budgetId;
    private Long teamId;

    @BeforeEach
    void setUp() {
        teamId = 10L;
        budgetId = 1L;
        budget = Budget.builder()
                .id(budgetId)
                .teamId(teamId)
                .amount(BigDecimal.valueOf(1_000_000))
                .build();
    }

    @Test
    void create_validBudget_returnsBudgetWithGeneratedId() {
        Budget budget = Budget.builder()
                .teamId(teamId)
                .amount(BigDecimal.valueOf(1_000_000))
                .build();

        when(budgetRepository.saveAndFlush(any(Budget.class))).thenAnswer(invocation -> {
            Budget toSave = invocation.getArgument(0);
            toSave.setId(1L);
            return toSave;
        });

        Budget created = budgetService.create(budget);

        assertThat(created.getId()).isNotNull();
        verify(budgetRepository).saveAndFlush(any(Budget.class));
    }

    @Test
    void update_existingBudget_success() {
        Budget updated = Budget.builder()
                .teamId(teamId)
                .amount(BigDecimal.valueOf(1_500_000))
                .build();

        when(budgetRepository.findById(budgetId)).thenReturn(Optional.of(budget));
        when(budgetRepository.save(any(Budget.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Budget result = budgetService.update(budgetId, updated);

        assertThat(result.getAmount()).isEqualTo(BigDecimal.valueOf(1_500_000));
        verify(budgetRepository).save(any(Budget.class));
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

        verify(budgetRepository).deleteById(budgetId);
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

        Budget result = budgetService.deduct(teamId, new UpdateBudgetRequestDto(BigDecimal.valueOf(200_000)));

        assertThat(result.getAmount().compareTo(BigDecimal.valueOf(800_000))).isZero();
        verify(transactionService).create(any(Transaction.class));
    }

    @Test
    void deduct_insufficientFunds_throwsException() {
        when(budgetRepository.findByTeamId(teamId)).thenReturn(Optional.of(budget));

        assertThatThrownBy(() -> budgetService.deduct(teamId, new UpdateBudgetRequestDto(BigDecimal.valueOf(2_000_000))))
                .isInstanceOf(InvalidOperationException.class)
                .hasMessage("Insufficient funds for deduction.");
    }

    @Test
    void add_validAmount_success() {
        when(budgetRepository.findByTeamId(teamId)).thenReturn(Optional.of(budget));

        Budget result = budgetService.add(teamId, new UpdateBudgetRequestDto(BigDecimal.valueOf(500_000)));

        assertThat(result.getAmount().compareTo(BigDecimal.valueOf(1_500_000))).isZero();
        verify(transactionService).create(any(Transaction.class));
    }

    @Test
    void transferFunds_success() {
        Long fromId = 2L;
        Long toId = 3L;
        Budget fromBudget = Budget.builder().id(4L).teamId(fromId).amount(BigDecimal.valueOf(1_000_000)).build();
        Budget toBudget = Budget.builder().id(5L).teamId(toId).amount(BigDecimal.valueOf(500_000)).build();

        when(budgetRepository.findByTeamId(fromId)).thenReturn(Optional.of(fromBudget));
        when(budgetRepository.findByTeamId(toId)).thenReturn(Optional.of(toBudget));

        TransferFundsDto dto = TransferFundsDto.builder()
                .fromTeamId(fromId)
                .toTeamId(toId)
                .amount(BigDecimal.valueOf(250_000))
                .build();

        budgetService.transferFunds(dto);


        assertThat(fromBudget.getAmount().compareTo(BigDecimal.valueOf(750_000))).isZero();
        assertThat(toBudget.getAmount().compareTo(BigDecimal.valueOf(750_000))).isZero();

        verify(transactionService).create(any(Transaction.class));
    }

    @Test
    void transferFunds_insufficientFunds_throwsException() {
        Long fromId = 6L;
        Long toId = 7L;
        Budget fromBudget = Budget.builder().teamId(fromId).amount(BigDecimal.valueOf(100_000)).build();
        Budget toBudget = Budget.builder().teamId(toId).amount(BigDecimal.valueOf(100_000)).build();

        when(budgetRepository.findByTeamId(fromId)).thenReturn(Optional.of(fromBudget));
        when(budgetRepository.findByTeamId(toId)).thenReturn(Optional.of(toBudget));

        TransferFundsDto dto = TransferFundsDto.builder()
                .fromTeamId(fromId)
                .toTeamId(toId)
                .amount(BigDecimal.valueOf(250_000))
                .build();

        assertThatThrownBy(() -> budgetService.transferFunds(dto))
                .isInstanceOf(InvalidOperationException.class)
                .hasMessage("Insufficient funds in source team.");
    }

    @Test
    void teamHasBudget_budgetExists_returnsTrue() {
        when(budgetRepository.findByTeamId(teamId)).thenReturn(Optional.of(Budget.builder().teamId(teamId).build()));

        boolean result = budgetService.teamHasBudget(teamId);

        assertThat(result).isTrue();
    }

    @Test
    void teamHasBudget_budgetDoesNotExist_returnsFalse() {
        when(budgetRepository.findByTeamId(teamId)).thenReturn(Optional.empty());

        boolean result = budgetService.teamHasBudget(teamId);

        assertThat(result).isFalse();
    }
}