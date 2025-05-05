package cz.fi.muni.pa165.finance.service;

import cz.fi.muni.pa165.api.financeService.TransferFundsDto;
import cz.fi.muni.pa165.data.enums.TransactionType;
import cz.fi.muni.pa165.exceptions.ConflictException;
import cz.fi.muni.pa165.exceptions.InvalidOperationException;
import cz.fi.muni.pa165.finance.data.model.Transaction;
import cz.fi.muni.pa165.exceptions.ResourceNotFoundException;
import cz.fi.muni.pa165.api.financeService.UpdateBudgetRequestDto;
import cz.fi.muni.pa165.finance.data.model.Budget;
import cz.fi.muni.pa165.finance.data.repository.BudgetRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Service
@Transactional
public class BudgetServiceImpl implements BudgetService {

    private final BudgetRepository budgetRepository;
    private final TransactionService transactionService;
    private final TeamServiceClient teamService;

    @Autowired
    public BudgetServiceImpl(BudgetRepository budgetRepository, TransactionService transactionService, TeamServiceClient teamService) {
        this.budgetRepository = budgetRepository;
        this.transactionService = transactionService;
        this.teamService = teamService;
    }

    @Override
    public Budget create(Budget newBudget) {
        budgetRepository.findByTeamId(newBudget.getTeamId())
                .ifPresent(budget -> {
                    throw new ConflictException("Budget for teamId " + newBudget.getTeamId() + " already exists");
                });

        Budget savedBudget = budgetRepository.saveAndFlush(newBudget);
        log.info("[BudgetService] Budget created with ID: {}", savedBudget.getId());
        return savedBudget;
    }

    @Override
    public Budget update(Long id, Budget updatedBudget) {
        Budget existingBudget = budgetRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Budget not found with ID: " + id));

        existingBudget.setAmount(updatedBudget.getAmount());

        return budgetRepository.save(existingBudget);
    }

    @Override
    @Transactional(readOnly = true)
    public Budget findById(Long id) {
        log.info("[BudgetService] Finding budget with ID: {}", id);
        return budgetRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("[BudgetService] Budget with ID {} not found", id);
                    return new ResourceNotFoundException("Budget with ID " + id + " not found.");
                });
    }

    @Override
    @Transactional(readOnly = true)
    public Budget findByTeamId(Long teamId) {
        log.info("[BudgetService] Finding budget for team ID: {}", teamId);
        return budgetRepository.findByTeamId(teamId)
                .orElseThrow(() -> {
                    log.warn("[BudgetService] Budget for team ID {} not found", teamId);
                    return new ResourceNotFoundException("Budget for team ID " + teamId + " not found.");
                });
    }

    @Override
    @Transactional(readOnly = true)
    public List<Budget> findAll() {
        log.info("[BudgetService] Retrieving all budgets");
        return budgetRepository.findAll();
    }

    @Override
    public void delete(Long id) {
        if (budgetRepository.findById(id).isEmpty()) {
            log.warn("[BudgetService] Delete failed. Budget with ID {} not found", id);
            throw new ResourceNotFoundException("Budget with ID " + id + " not found.");
        }
        budgetRepository.deleteById(id);
        log.info("[BudgetService] Budget with ID {} deleted", id);
    }

    @Override
    @Transactional
    public Budget deduct(Long teamId, UpdateBudgetRequestDto dto) {
        teamService.getTeamById(teamId);
        Budget budget = findByTeamId(teamId);
        BigDecimal amount = dto.getAmount();

        if (budget.getAmount().compareTo(amount) < 0) {
            throw new InvalidOperationException("Insufficient funds for deduction.");
        }

        budget.setAmount(budget.getAmount().subtract(amount));
        budgetRepository.save(budget);

        transactionService.create(Transaction.builder()
                .fromTeamId(teamId)
                .toTeamId(null)
                .amount(amount)
                .transferType(TransactionType.TRANSFER_OUT)
                .build());

        return budget;
    }

    @Override
    @Transactional
    public Budget add(Long teamId, UpdateBudgetRequestDto dto) {
        teamService.getTeamById(teamId);
        Budget budget = findByTeamId(teamId);
        BigDecimal amount = dto.getAmount();

        budget.setAmount(budget.getAmount().add(amount));
        budgetRepository.save(budget);

        transactionService.create(Transaction.builder()
                .fromTeamId(null)
                .toTeamId(teamId)
                .amount(amount)
                .transferType(TransactionType.TRANSFER_IN)
                .build());

        return budget;
    }

    @Override
    @Transactional
    public void transferFunds(TransferFundsDto dto) {
        teamService.getTeamById(dto.getFromTeamId());
        teamService.getTeamById(dto.getToTeamId());

        Budget from = findByTeamId(dto.getFromTeamId());
        Budget to = findByTeamId(dto.getToTeamId());
        BigDecimal amount = dto.getAmount();

        if (from.getAmount().compareTo(amount) < 0) {
            throw new InvalidOperationException("Insufficient funds in source team.");
        }

        from.setAmount(from.getAmount().subtract(amount));
        to.setAmount(to.getAmount().add(amount));
        budgetRepository.save(from);
        budgetRepository.save(to);

        transactionService.create(Transaction.builder()
                .fromTeamId(dto.getFromTeamId())
                .toTeamId(dto.getToTeamId())
                .amount(amount)
                .playerId(null)
                .transferType(TransactionType.TEAM_TRANSFER)
                .build());

        log.info("[BudgetService] Transferred {} from team {} to team {}", amount, dto.getFromTeamId(), dto.getToTeamId());
    }

    @Override
    @Transactional(readOnly = true)
    public boolean teamHasBudget(Long teamId) {
        return budgetRepository.findByTeamId(teamId).isPresent();
    }
}
