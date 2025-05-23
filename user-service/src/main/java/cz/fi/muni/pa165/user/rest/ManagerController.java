package cz.fi.muni.pa165.user.rest;

import java.util.List;

import cz.fi.muni.pa165.user.config.OpenApiConfig;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import cz.fi.muni.pa165.api.commonDto.ApiResponseDto;
import cz.fi.muni.pa165.api.openapi.ApiModificationResponses;
import cz.fi.muni.pa165.api.openapi.ApiReadOnlyStandardResponses;
import cz.fi.muni.pa165.api.userService.ManagerResponseDto;
import cz.fi.muni.pa165.user.api.dto.ManagerCreateDto;
import cz.fi.muni.pa165.user.facade.ManagerFacade;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping(path = "/managers", produces = MediaType.APPLICATION_JSON_VALUE)
public class ManagerController {

    private final ManagerFacade managerFacade;

    @Operation(summary = "Create a new manager", tags = {"Manager Management"})
    @ApiResponse(responseCode = "201", description = "Manager successfully created",
            content = @Content(schema = @Schema(implementation = ManagerResponseDto.class)))
    @ApiModificationResponses
    @SecurityRequirement(name = "Bearer", scopes = {"test_1"})
    @SecurityRequirement(name = "Bearer", scopes = {"test_2"})
    @SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME_NAME, scopes = {"test_1", "test_2"})
    @PostMapping
    public ResponseEntity<ApiResponseDto<ManagerResponseDto>> register(@Valid @RequestBody ManagerCreateDto dto) {
        log.info("[ManagerController] POST /managers - Attempt to create a new manager");
        ManagerResponseDto response = managerFacade.create(dto);
        log.info("[ManagerController] Manager created successfully with ID: {}", response.getId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponseDto.ok("Manager registered successfully", response));
    }

    @Operation(summary = "Get manager by e-mail", tags = "Manager Retrieval")
    @ApiResponse(responseCode = "200", description = "Manager found", content = @Content(schema = @Schema(implementation = ManagerResponseDto.class)))
    @ApiReadOnlyStandardResponses
    @GetMapping("/by-email/{email}")
    public ResponseEntity<ApiResponseDto<ManagerResponseDto>> getManagerByEmail(
            @Parameter(description = "Manager e-mail", required = true,
                    example = "alice@example.com")
            @PathVariable String email) {

        log.info("[ManagerController] GET /managers/by-email/{} – retrieving manager", email);
        ManagerResponseDto manager = managerFacade.getByEmail(email);
        log.debug("[ManagerController] Manager found: {}", manager);
        return ResponseEntity.ok(ApiResponseDto.ok("Manager retrieved", manager));
    }

    @Operation(summary = "Get manager by ID", tags = "Manager Retrieval")
    @ApiResponse(responseCode = "200", description = "Manager found", content = @Content(schema = @Schema(implementation = ManagerResponseDto.class)))
    @ApiReadOnlyStandardResponses
    @GetMapping("/by-id/{id}")
    public ResponseEntity<ApiResponseDto<ManagerResponseDto>> getManagerById(
            @Parameter(description = "Manager ID", required = true, example = "42")
            @PathVariable Long id) {

        log.info("[ManagerController] GET /managers/by-id/{} – retrieving manager", id);
        ManagerResponseDto manager = managerFacade.getById(id);
        log.debug("[ManagerController] Manager found: {}", manager);
        return ResponseEntity.ok(ApiResponseDto.ok("Manager retrieved", manager));
    }

    @Operation(summary = "Get all managers", tags = {"Manager Management"})
    @ApiResponse(responseCode = "200", description = "Managers found",
            content = @Content(schema = @Schema(implementation = ManagerResponseDto.class)))
    @ApiReadOnlyStandardResponses
    @GetMapping
    public ResponseEntity<List<ManagerResponseDto>> getManagers() {
        log.info("[ManagerController] GET /managers - Retrieving all managers");
        List<ManagerResponseDto> managers = managerFacade.getAll();
        log.debug("[ManagerController] Managers found: {}", managers);
        return ResponseEntity.ok(managers);
    }
}