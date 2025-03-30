package cz.fi.muni.pa165.team.data.repository;

import cz.fi.muni.pa165.team.data.model.Transaction;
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

    public List<Transaction> findByPlayerId(UUID playerId) {
        return transactions.values().stream()
                .filter(t -> t.getPlayer().getId().equals(playerId))
                .toList();
    }

    public List<Transaction> findByTeam(UUID teamId) {
        return transactions.values().stream()
                .filter(t -> t.getFromTeam().getId().equals(teamId) ||
                        (t.getToTeam() != null && t.getToTeam().getId().equals(teamId)))
                .toList();
    }
}
