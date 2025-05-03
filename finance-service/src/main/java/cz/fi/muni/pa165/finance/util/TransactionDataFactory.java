package cz.fi.muni.pa165.finance.util;

import cz.fi.muni.pa165.data.enums.TransactionType;
import cz.fi.muni.pa165.finance.data.model.Transaction;

import java.math.BigDecimal;

public class TransactionDataFactory {

    public static Transaction createTransaction(Long fromTeamId, Long toTeamId, Long playerId, BigDecimal amount, TransactionType type) {
        return Transaction.builder()
                .fromTeamId(fromTeamId)
                .toTeamId(toTeamId)
                .playerId(playerId)
                .amount(amount)
                .transferType(type)
                .build();
    }
}