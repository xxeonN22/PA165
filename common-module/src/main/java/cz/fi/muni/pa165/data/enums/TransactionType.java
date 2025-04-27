package cz.fi.muni.pa165.data.enums;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Type of transaction: budget adjustment, team transfer, or player-related transfer")
public enum TransactionType {
    TRANSFER_IN,
    TRANSFER_OUT,
    BUDGET_ADJUSTMENT,
    TEAM_TRANSFER
}