package cz.fi.muni.pa165.finance.util;

import cz.fi.muni.pa165.data.enums.TransferType;
import cz.fi.muni.pa165.api.financeService.TransactionDto;
import cz.fi.muni.pa165.finance.api.dto.TransactionRequestDto;
import cz.fi.muni.pa165.finance.data.model.Transaction;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.UUID;

public class TransactionTestDataFactory {

    public static final UUID DEFAULT_TRANSACTION_ID = UUID.fromString("33333333-3333-3333-3333-333333333333");
    public static final UUID FROM_TEAM_ID = UUID.fromString("44444444-4444-4444-4444-444444444444");
    public static final UUID TO_TEAM_ID = UUID.fromString("55555555-5555-5555-5555-555555555555");
    public static final UUID PLAYER_ID = UUID.fromString("66666666-6666-6666-6666-666666666666");

    public static Transaction createTransaction() {
        return Transaction.builder()
                .id(DEFAULT_TRANSACTION_ID)
                .fromTeamId(FROM_TEAM_ID)
                .toTeamId(TO_TEAM_ID)
                .playerId(PLAYER_ID)
                .amount(250_000f)
                .transferType(TransferType.TRANSFER_OUT)
                .timestamp(
                        LocalDateTime.of(2025, 4, 3, 12, 0)
                                .atZone(ZoneId.of("UTC"))
                                .toInstant()
                )
                .build();
    }

    public static TransactionRequestDto createTransactionRequestDto() {
        return TransactionRequestDto.builder()
                .fromTeamId(FROM_TEAM_ID)
                .toTeamId(TO_TEAM_ID)
                .playerId(PLAYER_ID)
                .amount(250_000f)
                .transferType(TransferType.TRANSFER_OUT)
                .build();
    }

    public static TransactionDto createTransactionDto() {
        return TransactionDto.builder()
                .id(DEFAULT_TRANSACTION_ID)
                .fromTeamId(FROM_TEAM_ID)
                .toTeamId(TO_TEAM_ID)
                .playerId(PLAYER_ID)
                .amount(250_000f)
                .transferType(TransferType.TRANSFER_OUT)
                .timestamp(
                        LocalDateTime.of(2025, 4, 3, 12, 0)
                                .atZone(ZoneId.of("UTC"))
                                .toInstant()
                )
                .build();
    }
}