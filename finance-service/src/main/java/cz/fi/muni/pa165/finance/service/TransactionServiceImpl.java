package cz.fi.muni.pa165.finance.service;

import cz.fi.muni.pa165.exceptions.ResourceNotFoundException;
import cz.fi.muni.pa165.finance.data.model.Transaction;
import cz.fi.muni.pa165.finance.data.repository.TransactionRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository transactionRepository;

    public TransactionServiceImpl(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    @Override
    public Transaction create(Transaction transaction) {
        UUID id = UUID.randomUUID();
        transaction.setId(id);
        transactionRepository.save(transaction);
        log.info("[TransactionService] Transaction created with ID: {}", id);
        return transaction;
    }

    @Override
    public Transaction findById(UUID id) {
        log.info("[TransactionService] Finding transaction with ID: {}", id);
        return transactionRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("[TransactionService] Transaction with ID {} not found", id);
                    return new ResourceNotFoundException("Transaction with ID " + id + " not found.");
                });
    }

    @Override
    public List<Transaction> findAll() {
        log.info("[TransactionService] Retrieving all transactions");
        return transactionRepository.findAll();
    }

    @Override
    public void delete(UUID id) {
        if (transactionRepository.findById(id).isEmpty()) {
            log.warn("[TransactionService] Delete failed. Transaction with ID {} not found", id);
            throw new ResourceNotFoundException("Transaction with ID " + id + " not found.");
        }
        transactionRepository.delete(id);
        log.info("[TransactionService] Transaction with ID {} deleted", id);
    }
}