package cz.fi.muni.pa165.finance.service;

import cz.fi.muni.pa165.exceptions.ResourceNotFoundException;
import cz.fi.muni.pa165.finance.data.model.Transaction;
import cz.fi.muni.pa165.finance.data.repository.TransactionRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@Transactional
public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository transactionRepository;

    @Autowired
    public TransactionServiceImpl(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    @Override
    public Transaction create(Transaction transaction) {
        Transaction savedTransaction = transactionRepository.save(transaction);
        log.info("[TransactionService] Transaction created");
        return savedTransaction;
    }

    @Override
    @Transactional(readOnly = true)
    public Transaction findById(Long id) {
        log.info("[TransactionService] Finding transaction with ID: {}", id);
        return transactionRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("[TransactionService] Transaction with ID {} not found", id);
                    return new ResourceNotFoundException("Transaction with ID " + id + " not found.");
                });
    }

    @Override
    @Transactional(readOnly = true)
    public List<Transaction> findAll() {
        log.info("[TransactionService] Retrieving all transactions");
        return transactionRepository.findAll();
    }

    @Override
    public void delete(Long id) {
        if (transactionRepository.findById(id).isEmpty()) {
            log.warn("[TransactionService] Delete failed. Transaction with ID {} not found", id);
            throw new ResourceNotFoundException("Transaction with ID " + id + " not found.");
        }
        transactionRepository.deleteById(id);
        log.info("[TransactionService] Transaction with ID {} deleted", id);
    }
}
