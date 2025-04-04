package cz.fi.muni.pa165.finance.service;

import cz.fi.muni.pa165.api.financeService.TransferFundsDto;
import cz.fi.muni.pa165.data.enums.TransferType;
import cz.fi.muni.pa165.exceptions.ResourceNotFoundException;
import cz.fi.muni.pa165.finance.api.dto.UpdateBudgetRequestDto;
import cz.fi.muni.pa165.finance.data.model.Budget;
import cz.fi.muni.pa165.finance.data.model.Transaction;
import cz.fi.muni.pa165.finance.data.repository.BudgetRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
public class BudgetServiceImpl implements BudgetService {

    private final BudgetRepository budgetRepository;

    private final TransactionService transactionService;

    private final TeamServiceClient teamService;

    public BudgetServiceImpl(BudgetRepository budgetRepository, TransactionService transactionService, TeamServiceClient teamService) {
        this.budgetRepository = budgetRepository;
        this.transactionService = transactionService;
        this.teamService = teamService;
    }

    @Override
    public Budget create(Budget budget) {
        UUID id = UUID.randomUUID();
        budget.setId(id);
        budgetRepository.save(budget);
        log.info("[BudgetService] Budget created with ID: {}", id);
        return budget;
    }

    @Override
    public Budget update(UUID id, Budget updatedBudget) {
        if (budgetRepository.findById(id).isEmpty()) {
            log.warn("[BudgetService] Update failed. Budget with ID {} not found", id);
            throw new ResourceNotFoundException("Budget not found with ID: " + id);
        }
        updatedBudget.setId(id);
        budgetRepository.save(updatedBudget);
        log.info("[BudgetService] Budget with ID {} updated successfully", id);
        return updatedBudget;
    }

    @Override
    public Budget findById(UUID id) {
        log.info("[BudgetService] Finding budget with ID: {}", id);
        return budgetRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("[BudgetService] Budget with ID {} not found", id);
                    return new ResourceNotFoundException("Budget with ID " + id + " not found.");
                });
    }

    @Override
    public Budget findByTeamId(UUID teamId) {
        log.info("[BudgetService] Finding budget for team ID: {}", teamId);
        return budgetRepository.findByTeamId(teamId)
                .orElseThrow(() -> {
                    log.warn("[BudgetService] Budget for team ID {} not found", teamId);
                    return new ResourceNotFoundException("Budget for team ID " + teamId + " not found.");
                });
    }

    @Override
    public List<Budget> findAll() {
        log.info("[BudgetService] Retrieving all budgets");
        return budgetRepository.findAll();
    }

    @Override
    public void delete(UUID id) {
        if (budgetRepository.findById(id).isEmpty()) {
            log.warn("[BudgetService] Delete failed. Budget with ID {} not found", id);
            throw new ResourceNotFoundException("Budget with ID " + id + " not found.");
        }

        budgetRepository.delete(id);
        log.info("[BudgetService] Budget with ID {} deleted", id);
    }

    @Override
    public Budget deduct(UUID teamId, UpdateBudgetRequestDto dto) {
        teamService.getTeamById(teamId);

        Budget budget = findByTeamId(teamId);
        float amount = dto.getAmount();

        if (budget.getAmount() < amount) {
            throw new IllegalArgumentException("Insufficient funds for deduction.");
        }

        budget.setAmount(budget.getAmount() - amount);
        budgetRepository.save(budget);

        transactionService.create(Transaction.builder()
                .id(UUID.randomUUID())
                .fromTeamId(teamId)
                .toTeamId(null)
                .amount(amount)
                .transferType(TransferType.TRANSFER_OUT)
                .timestamp(Instant.now(Clock.systemUTC()))
                .build());

        return budget;
    }

    @Override
    public Budget add(UUID teamId, UpdateBudgetRequestDto dto) {
        teamService.getTeamById(teamId);

        Budget budget = findByTeamId(teamId);
        float amount = dto.getAmount();

        budget.setAmount(budget.getAmount() + amount);
        budgetRepository.save(budget);

        transactionService.create(Transaction.builder()
                .id(UUID.randomUUID())
                .fromTeamId(null)
                .toTeamId(teamId)
                .amount(amount)
                .transferType(TransferType.TRANSFER_IN)
                .timestamp(Instant.now(Clock.systemUTC()))
                .build());

        return budget;
    }

    @Override
    public void transferFunds(TransferFundsDto dto) {
        teamService.getTeamById(dto.getFromTeamId());
        teamService.getTeamById(dto.getToTeamId());

        Budget from = findByTeamId(dto.getFromTeamId());
        Budget to = findByTeamId(dto.getToTeamId());
        float amount = dto.getAmount();

        if (from.getAmount() < amount) {
            throw new IllegalArgumentException("Insufficient funds in source team.");
        }

        from.setAmount(from.getAmount() - amount);
        to.setAmount(to.getAmount() + amount);
        budgetRepository.save(from);
        budgetRepository.save(to);

        transactionService.create(Transaction.builder()
                .id(UUID.randomUUID())
                .fromTeamId(dto.getFromTeamId())
                .toTeamId(dto.getToTeamId())
                .amount(amount)
                .playerId(null)
                .transferType(TransferType.TEAM_TRANSFER)
                .timestamp(Instant.now(Clock.systemUTC()))
                .build());

        log.info("[BudgetService] Transferred {} from team {} to team {}", amount, dto.getFromTeamId(), dto.getToTeamId());
    }
}