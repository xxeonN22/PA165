package cz.fi.muni.pa165.team.data.enums;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Type of transfer", example = "TRANSFER_IN", allowableValues = {"TRANSFER_IN", "TRANSFER_OUT"})
public enum TransferType {
    TRANSFER_IN,
    TRANSFER_OUT,
}