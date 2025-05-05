package cz.fi.muni.pa165.finance.facade;

import cz.fi.muni.pa165.api.financeService.TransactionDto;
import cz.fi.muni.pa165.finance.api.dto.TransactionRequestDto;
import cz.fi.muni.pa165.finance.data.model.Transaction;
import cz.fi.muni.pa165.finance.mappers.TransactionMapper;
import cz.fi.muni.pa165.finance.service.TransactionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class TransactionFacadeImpl implements TransactionFacade {

    private final TransactionService transactionService;
    private final TransactionMapper mapper;

    @Autowired
    public TransactionFacadeImpl(TransactionService transactionService, TransactionMapper mapper) {
        this.transactionService = transactionService;
        this.mapper = mapper;
    }

    @Override
    public TransactionDto create(TransactionRequestDto dto) {
        log.info("[TransactionFacade] - Creating new transaction");
        Transaction transaction = mapper.toEntity(dto);
        Transaction saved = transactionService.create(transaction);
        return mapper.toDto(saved);
    }

    @Override
    public TransactionDto findById(Long id) {
        log.info("[TransactionFacade] - Finding transaction by ID: {}", id);
        return mapper.toDto(transactionService.findById(id));
    }

    @Override
    public List<TransactionDto> findAll() {
        log.info("[TransactionFacade] - Retrieving all transactions");
        return transactionService.findAll().stream()
                .map(mapper::toDto)
                .toList();
    }

    @Override
    public void delete(Long id) {
        log.info("[TransactionFacade] - Deleting transaction with ID: {}", id);
        transactionService.delete(id);
    }
}