package cz.fi.muni.pa165.finance.config;

import cz.fi.muni.pa165.data.enums.TransferType;
import cz.fi.muni.pa165.finance.data.model.Budget;
import cz.fi.muni.pa165.finance.data.model.Transaction;
import cz.fi.muni.pa165.finance.data.repository.BudgetRepository;
import cz.fi.muni.pa165.finance.data.repository.TransactionRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Instant;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class InsertInitialDataService {

    private final BudgetRepository budgetRepository;
    private final TransactionRepository transactionRepository;

    @PostConstruct
    public void insertInitialBudgetsAndTransactions() {
        log.info("[InsertInitialDataService] Inserting initial finance data...");

        for (int i = 1; i <= 3; i++) {
            UUID teamId = UUID.randomUUID();
            UUID budgetId = UUID.randomUUID();

            Budget budget = Budget.builder()
                    .id(budgetId)
                    .teamId(teamId)
                    .amount(1_000_000f + i * 250_000f)
                    .build();

            budgetRepository.save(budget);
            log.info("[InsertInitialDataService] Created budget for team {}", teamId);

            Transaction transaction = Transaction.builder()
                    .id(UUID.randomUUID())
                    .fromTeamId(null)
                    .toTeamId(teamId)
                    .playerId(null)
                    .amount(budget.getAmount())
                    .transferType(TransferType.ADMIN_ADJUSTMENT)
                    .timestamp(Instant.now(Clock.systemUTC()))
                    .build();

            transactionRepository.save(transaction);
            log.info("[InsertInitialDataService] Created initial transaction for team {}", teamId);
        }

        log.info("[InsertInitialDataService] Initial data inserted.");
    }
}