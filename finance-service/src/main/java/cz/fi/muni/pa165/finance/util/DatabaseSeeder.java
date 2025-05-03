package cz.fi.muni.pa165.finance.util;

import cz.fi.muni.pa165.data.enums.TransactionType;
import cz.fi.muni.pa165.finance.data.model.Budget;
import cz.fi.muni.pa165.finance.data.model.Transaction;
import cz.fi.muni.pa165.finance.data.repository.BudgetRepository;
import cz.fi.muni.pa165.finance.data.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
@Profile("dev")
@RequiredArgsConstructor
@Slf4j
public class DatabaseSeeder implements ApplicationRunner {

    private final BudgetRepository budgetRepository;
    private final TransactionRepository transactionRepository;

    @Value("${app.db.seed:false}")
    private boolean seedEnabled;

    @Value("${app.db.clear:false}")
    private boolean shouldClear;

    @Override
    public void run(ApplicationArguments args) {
        if (shouldClear) {
            log.warn("[DatabaseSeeder] Clearing budgets and transactions...");
            transactionRepository.deleteAll();
            budgetRepository.deleteAll();
        }

        if (!seedEnabled) return;

        if (budgetRepository.count() > 0 || transactionRepository.count() > 0) {
            log.info("[DatabaseSeeder] Budgets or Transactions already exist, skipping seed.");
            return;
        }

        log.info("[DatabaseSeeder] Seeding budgets and transactions...");

        List<Budget> budgets = List.of(
                BudgetDataFactory.createBudget(1L, BigDecimal.valueOf(5_000_000)),
                BudgetDataFactory.createBudget(2L, BigDecimal.valueOf(4_500_000)),
                BudgetDataFactory.createBudget(3L, BigDecimal.valueOf(4_200_000)),
                BudgetDataFactory.createBudget(4L, BigDecimal.valueOf(4_800_000))
        );
        budgetRepository.saveAll(budgets);

        List<Transaction> transactions = List.of(
                TransactionDataFactory.createTransaction(1L, 2L, 1L, BigDecimal.valueOf(1_200_000), TransactionType.TRANSFER_OUT),
                TransactionDataFactory.createTransaction(2L, 1L, 1L, BigDecimal.valueOf(1_200_000), TransactionType.TRANSFER_IN),

                TransactionDataFactory.createTransaction(4L, 3L, 8L, BigDecimal.valueOf(1_300_000), TransactionType.TRANSFER_OUT),
                TransactionDataFactory.createTransaction(3L, 4L, 8L, BigDecimal.valueOf(1_300_000), TransactionType.TRANSFER_IN),

                TransactionDataFactory.createTransaction(null, 1L, null, BigDecimal.valueOf(500_000), TransactionType.BUDGET_ADJUSTMENT),
                TransactionDataFactory.createTransaction(2L, null, null, BigDecimal.valueOf(300_000), TransactionType.BUDGET_ADJUSTMENT)
        );
        transactionRepository.saveAll(transactions);

        log.info("[DatabaseSeeder] Seeding complete.");
    }
}