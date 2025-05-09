package cz.fi.muni.pa165.finance.rest;

import cz.fi.muni.pa165.api.commonDto.ApiResponseDto;
import cz.fi.muni.pa165.api.financeService.TransactionDto;
import cz.fi.muni.pa165.api.openapi.ApiDeleteResponses;
import cz.fi.muni.pa165.api.openapi.ApiModificationResponses;
import cz.fi.muni.pa165.api.openapi.ApiReadOnlyStandardResponses;
import cz.fi.muni.pa165.finance.api.dto.TransactionRequestDto;
import cz.fi.muni.pa165.finance.config.OpenApiConfig;
import cz.fi.muni.pa165.finance.facade.TransactionFacade;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@Validated
@RestController
@RequestMapping(path = "/transactions", produces = MediaType.APPLICATION_JSON_VALUE)
public class TransactionController {

    private final TransactionFacade transactionFacade;

    public TransactionController(TransactionFacade transactionFacade) {
        this.transactionFacade = transactionFacade;
    }

    @Operation(summary = "Create a new transaction record", tags = {"Transaction Management"})
    @ApiResponse(responseCode = "201", description = "Transaction successfully created",
            content = @Content(schema = @Schema(implementation = TransactionDto.class)))
    @ApiModificationResponses
    @SecurityRequirement(name = "Bearer", scopes = {"test_1"})
    @SecurityRequirement(name = "Bearer", scopes = {"test_2"})
    @SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME_NAME, scopes = {"test_1", "test_2"})
    @PostMapping
    public ResponseEntity<ApiResponseDto<TransactionDto>> create(@Valid @RequestBody TransactionRequestDto dto) {
        log.info("[TransactionController] Creating new transaction for transactionType: {}", dto.getTransferType());
        TransactionDto response = transactionFacade.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponseDto.ok("Transaction created successfully", response));
    }

    @Operation(summary = "Delete a transaction", tags = {"Transaction Management"})
    @ApiResponse(responseCode = "204", description = "Transaction successfully deleted")
    @ApiDeleteResponses
    @SecurityRequirement(name = "Bearer", scopes = {"test_2"})
    @SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME_NAME, scopes = {"test_2"})
    @DeleteMapping("/{transactionId}")
    public ResponseEntity<Void> delete(
            @Parameter(description = "Transaction ID", required = true) @PathVariable Long transactionId) {
        log.info("[TransactionController] Deleting transaction with ID: {}", transactionId);
        transactionFacade.delete(transactionId);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Get transaction by ID", tags = {"Transaction Retrieval"})
    @ApiResponse(responseCode = "200", description = "Transaction found",
            content = @Content(schema = @Schema(implementation = TransactionDto.class)))
    @ApiReadOnlyStandardResponses
    @GetMapping("/{transactionId}")
    public ResponseEntity<ApiResponseDto<TransactionDto>> getById(
            @Parameter(description = "Transaction ID", required = true) @PathVariable Long transactionId) {
        log.info("[TransactionController] Retrieving transaction with ID: {}", transactionId);
        TransactionDto response = transactionFacade.findById(transactionId);
        return ResponseEntity.ok(ApiResponseDto.ok("Transaction retrieved", response));
    }

    @Operation(summary = "Get all transactions", tags = {"Transaction Retrieval"})
    @ApiResponse(responseCode = "200", description = "List of all transactions",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = TransactionDto.class))))
    @ApiReadOnlyStandardResponses
    @GetMapping
    public ResponseEntity<ApiResponseDto<List<TransactionDto>>> getAll() {
        log.info("[TransactionController] Retrieving all transactions");
        List<TransactionDto> transactions = transactionFacade.findAll();
        return ResponseEntity.ok(ApiResponseDto.ok("Transactions retrieved", transactions));
    }
}