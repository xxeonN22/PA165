package cz.fi.muni.pa165.finance.util;

import cz.fi.muni.pa165.api.financeService.TransactionDto;
import cz.fi.muni.pa165.data.enums.TransferType;
import cz.fi.muni.pa165.finance.api.dto.TransactionRequestDto;
import cz.fi.muni.pa165.finance.data.model.Transaction;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;

public class TransactionTestDataFactory {

    public static final Long DEFAULT_TRANSACTION_ID = 1L;
    public static final Long FROM_TEAM_ID = 2L;
    public static final Long TO_TEAM_ID = 3L;
    public static final Long PLAYER_ID = 4L;

    public static Transaction createTransaction() {
        return Transaction.builder()
                .fromTeamId(FROM_TEAM_ID)
                .toTeamId(TO_TEAM_ID)
                .playerId(PLAYER_ID)
                .amount(BigDecimal.valueOf(250_000))
                .transferType(TransferType.TRANSFER_OUT)
                .build();
    }

    public static TransactionRequestDto createTransactionRequestDto() {
        return TransactionRequestDto.builder()
                .fromTeamId(FROM_TEAM_ID)
                .toTeamId(TO_TEAM_ID)
                .playerId(PLAYER_ID)
                .amount(BigDecimal.valueOf(250_000))
                .transferType(TransferType.TRANSFER_OUT)
                .build();
    }

    public static TransactionDto createTransactionDto() {
        return TransactionDto.builder()
                .id(DEFAULT_TRANSACTION_ID)
                .fromTeamId(FROM_TEAM_ID)
                .toTeamId(TO_TEAM_ID)
                .playerId(PLAYER_ID)
                .amount(BigDecimal.valueOf(250_000))
                .transferType(TransferType.TRANSFER_OUT)
                .timestamp(
                        LocalDateTime.of(2025, 4, 3, 12, 0)
                                .atZone(ZoneId.of("UTC"))
                                .toInstant()
                )
                .build();
    }

    public static TransactionRequestDto createInvalidTransactionRequestDto() {
        return TransactionRequestDto.builder()
                .fromTeamId(null)
                .toTeamId(null)
                .amount(BigDecimal.valueOf(-500))
                .transferType(null)
                .build();
    }
}