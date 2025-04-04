package cz.fi.muni.pa165.finance.data.repository;

import cz.fi.muni.pa165.finance.data.model.Transaction;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public class TransactionRepository {

    private final Map<UUID, Transaction> transactions = new HashMap<>();

    public Optional<Transaction> findById(UUID id) {
        return Optional.ofNullable(transactions.get(id));
    }

    public List<Transaction> findAll() {
        return new ArrayList<>(transactions.values());
    }

    public void save(Transaction transaction) {
        transactions.put(transaction.getId(), transaction);
    }

    public void delete(UUID id) {
        transactions.remove(id);
    }
}