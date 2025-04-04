package cz.fi.muni.pa165.data.enums;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Type of transfer (TRANSFER_IN = player joins a team, TRANSFER_OUT = player leaves the team, ADMIN_ADJUSTMENT = manual change by admin, TEAM_TRANSFER = budget transfer between teams)")
public enum TransferType {
    TRANSFER_IN, TRANSFER_OUT, ADMIN_ADJUSTMENT, TEAM_TRANSFER
}