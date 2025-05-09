package cz.fi.muni.pa165.finance.rest;

import cz.fi.muni.pa165.api.commonDto.ApiResponseDto;
import cz.fi.muni.pa165.api.financeService.BudgetRequestDto;
import cz.fi.muni.pa165.api.financeService.BudgetResponseDto;
import cz.fi.muni.pa165.api.financeService.TransferFundsDto;
import cz.fi.muni.pa165.api.financeService.UpdateBudgetRequestDto;
import cz.fi.muni.pa165.api.openapi.ApiDeleteResponses;
import cz.fi.muni.pa165.api.openapi.ApiModificationResponses;
import cz.fi.muni.pa165.api.openapi.ApiReadOnlyStandardResponses;
import cz.fi.muni.pa165.api.openapi.ApiUnprocessableEntityResponse;
import cz.fi.muni.pa165.finance.config.OpenApiConfig;
import cz.fi.muni.pa165.finance.facade.BudgetFacade;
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
@RequestMapping(path = "/budgets", produces = MediaType.APPLICATION_JSON_VALUE)
public class BudgetController {

    private final BudgetFacade budgetFacade;

    public BudgetController(BudgetFacade budgetFacade) {
        this.budgetFacade = budgetFacade;
    }

    @Operation(summary = "Create a new budget", tags = {"Budget Management"})
    @ApiResponse(responseCode = "201", description = "Budget successfully created",
            content = @Content(schema = @Schema(implementation = BudgetResponseDto.class)))
    @ApiModificationResponses
    @PostMapping
    @SecurityRequirement(name = "Bearer", scopes = {"test_1"})
    @SecurityRequirement(name = "Bearer", scopes = {"test_2"})
    @SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME_NAME, scopes = {"test_1", "test_2"})
    public ResponseEntity<ApiResponseDto<BudgetResponseDto>> create(@Valid @RequestBody BudgetRequestDto dto) {
        log.info("[BudgetController] Creating budget for team {}", dto.getTeamId());
        BudgetResponseDto response = budgetFacade.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponseDto.ok("Budget created successfully", response));
    }

    @Operation(summary = "Update a budget", tags = {"Budget Management"})
    @ApiResponse(responseCode = "200", description = "Budget successfully updated",
            content = @Content(schema = @Schema(implementation = BudgetResponseDto.class)))
    @ApiModificationResponses
    @PutMapping("/{budgetId}")
    @SecurityRequirement(name = "Bearer", scopes = {"test_1"})
    @SecurityRequirement(name = "Bearer", scopes = {"test_2"})
    @SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME_NAME, scopes = {"test_1", "test_2"})
    public ResponseEntity<ApiResponseDto<BudgetResponseDto>> update(
            @Parameter(description = "Budget ID") @PathVariable Long budgetId,
            @Valid @RequestBody UpdateBudgetRequestDto dto) {
        log.info("[BudgetController] Updating budget {}", budgetId);
        BudgetResponseDto response = budgetFacade.update(budgetId, dto);
        return ResponseEntity.ok(ApiResponseDto.ok("Budget updated successfully", response));
    }

    @Operation(summary = "Delete a budget", tags = {"Budget Management"})
    @ApiResponse(responseCode = "204", description = "Budget deleted")
    @ApiDeleteResponses
    @DeleteMapping("/{budgetId}")
    @SecurityRequirement(name = "Bearer", scopes = {"test_2"})
    @SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME_NAME, scopes = {"test_2"})
    public ResponseEntity<Void> delete(
            @Parameter(description = "Budget ID") @PathVariable Long budgetId) {
        log.info("[BudgetController] Deleting budget {}", budgetId);
        budgetFacade.delete(budgetId);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Get budget by ID", tags = {"Budget Retrieval"})
    @ApiResponse(responseCode = "200", description = "Budget found",
            content = @Content(schema = @Schema(implementation = BudgetResponseDto.class)))
    @ApiReadOnlyStandardResponses
    @GetMapping("/{budgetId}")
    public ResponseEntity<ApiResponseDto<BudgetResponseDto>> getById(
            @Parameter(description = "Budget ID") @PathVariable Long budgetId) {
        log.info("[BudgetController] Retrieving budget {}", budgetId);
        return ResponseEntity.ok(ApiResponseDto.ok("Budget retrieved", budgetFacade.findById(budgetId)));
    }

    @Operation(summary = "Get budget by team ID", tags = {"Budget Retrieval"})
    @ApiResponse(responseCode = "200", description = "Budget found",
            content = @Content(schema = @Schema(implementation = BudgetResponseDto.class)))
    @ApiReadOnlyStandardResponses
    @GetMapping("/team/{teamId}")
    public ResponseEntity<ApiResponseDto<BudgetResponseDto>> getByTeamId(
            @Parameter(description = "Team ID") @PathVariable Long teamId) {
        log.info("[BudgetController] Retrieving budget for team {}", teamId);
        return ResponseEntity.ok(ApiResponseDto.ok("Budget retrieved", budgetFacade.findByTeamId(teamId)));
    }

    @Operation(summary = "Get all budgets", tags = {"Budget Retrieval"})
    @ApiResponse(responseCode = "200", description = "List of all budgets",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = BudgetResponseDto.class))))
    @ApiReadOnlyStandardResponses
    @GetMapping
    public ResponseEntity<ApiResponseDto<List<BudgetResponseDto>>> getAll() {
        log.info("[BudgetController] Retrieving all budgets");
        return ResponseEntity.ok(ApiResponseDto.ok("Budgets retrieved", budgetFacade.findAll()));
    }

    @Operation(summary = "Deduct amount from team's budget", tags = {"Budget Transactions"})
    @ApiResponse(responseCode = "200", description = "Amount deducted",
            content = @Content(schema = @Schema(implementation = BudgetResponseDto.class)))
    @ApiModificationResponses
    @ApiUnprocessableEntityResponse
    @SecurityRequirement(name = "Bearer", scopes = {"test_1"})
    @SecurityRequirement(name = "Bearer", scopes = {"test_2"})
    @SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME_NAME, scopes = {"test_1", "test_2"})
    @PostMapping("/{teamId}/deduct")
    public ResponseEntity<ApiResponseDto<BudgetResponseDto>> deductFromBudget(
            @Parameter(description = "Team ID") @PathVariable Long teamId,
            @Valid @RequestBody UpdateBudgetRequestDto dto) {
        log.info("[BudgetController] Deducting {} from team {}", dto.getAmount(), teamId);
        return ResponseEntity.ok(ApiResponseDto.ok("Amount deducted", budgetFacade.deduct(teamId, dto)));
    }

    @Operation(summary = "Add amount to team's budget", tags = {"Budget Transactions"})
    @ApiResponse(responseCode = "200", description = "Amount added",
            content = @Content(schema = @Schema(implementation = BudgetResponseDto.class)))
    @ApiModificationResponses
    @ApiUnprocessableEntityResponse
    @SecurityRequirement(name = "Bearer", scopes = {"test_1"})
    @SecurityRequirement(name = "Bearer", scopes = {"test_2"})
    @SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME_NAME, scopes = {"test_1", "test_2"})
    @PostMapping("/{teamId}/add")
    public ResponseEntity<ApiResponseDto<BudgetResponseDto>> addToBudget(
            @Parameter(description = "Team ID") @PathVariable Long teamId,
            @Valid @RequestBody UpdateBudgetRequestDto dto) {
        log.info("[BudgetController] Adding {} to team {}", dto.getAmount(), teamId);
        return ResponseEntity.ok(ApiResponseDto.ok("Amount added", budgetFacade.add(teamId, dto)));
    }

    @Operation(summary = "Transfer funds between teams", tags = {"Budget Transactions"})
    @ApiResponse(responseCode = "204", description = "Transfer completed")
    @ApiModificationResponses
    @PostMapping("/transfer")
    @SecurityRequirement(name = "Bearer", scopes = {"test_1"})
    @SecurityRequirement(name = "Bearer", scopes = {"test_2"})
    @SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME_NAME, scopes = {"test_1", "test_2"})
    public ResponseEntity<Void> transferFunds(@Valid @RequestBody TransferFundsDto dto) {
        log.info("[BudgetController] Transferring {} from team {} to team {}", dto.getAmount(), dto.getFromTeamId(), dto.getToTeamId());
        budgetFacade.transferFunds(dto);
        return ResponseEntity.noContent().build();
    }
}