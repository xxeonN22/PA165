package cz.fi.muni.pa165.finance.data.repository;

import cz.fi.muni.pa165.finance.data.model.Transaction;
import cz.fi.muni.pa165.data.enums.TransferType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    List<Transaction> findByFromTeamId(Long fromTeamId);

    List<Transaction> findByToTeamId(Long toTeamId);
}

