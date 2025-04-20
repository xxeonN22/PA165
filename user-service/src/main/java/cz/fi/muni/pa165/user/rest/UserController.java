package cz.fi.muni.pa165.user.rest;

import cz.fi.muni.pa165.api.commonDto.ApiResponseDto;
import cz.fi.muni.pa165.api.openapi.ApiDeleteResponses;
import cz.fi.muni.pa165.api.openapi.ApiLoginResponses;
import cz.fi.muni.pa165.api.openapi.ApiModificationResponses;
import cz.fi.muni.pa165.api.openapi.ApiReadOnlyStandardResponses;
import cz.fi.muni.pa165.api.userService.UserResponseDto;
import cz.fi.muni.pa165.user.api.dto.UserLoginRequestDto;
import cz.fi.muni.pa165.user.api.dto.UserLoginResponseDto;
import cz.fi.muni.pa165.user.api.dto.UserRegisterRequestDto;
import cz.fi.muni.pa165.user.api.dto.UserUpdateRequestDto;
import cz.fi.muni.pa165.user.facade.UserFacade;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Slf4j
@Validated
@RestController
@RequestMapping("/users")
public class UserController {

    private final UserFacade userFacade;

    public UserController(UserFacade userFacade) {
        this.userFacade = userFacade;
    }

    @Operation(summary = "Register a new user", tags = {"User Management"})
    @ApiResponse(responseCode = "201", description = "User successfully registered",
            content = @Content(schema = @Schema(implementation = UserResponseDto.class)))
    @ApiModificationResponses
    @PostMapping("/register")
    public ResponseEntity<ApiResponseDto<UserResponseDto>> register(@Valid @RequestBody UserRegisterRequestDto dto) {
        log.info("[UserController] POST /users/register - Attempt to register user with email: {}", dto.getEmail());
        UserResponseDto response = userFacade.register(dto);
        log.info("[UserController] User registered successfully with ID: {}", response.getId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponseDto.ok("User registered successfully", response));
    }

    @Operation(summary = "Login with email and password", tags = {"User Authentication"})
    @ApiResponse(responseCode = "200", description = "Login successful",
            content = @Content(schema = @Schema(implementation = UserLoginResponseDto.class)))
    @ApiLoginResponses
    @PostMapping("/login")
    public ResponseEntity<ApiResponseDto<UserLoginResponseDto>> login(@Valid @RequestBody UserLoginRequestDto dto) {
        log.info("[UserController] POST /users/login - Login attempt for email: {}", dto.getEmail());
        UserLoginResponseDto response = userFacade.authenticate(dto);
        log.info("[UserController] Login successful for user: {}", response.getUserName());
        return ResponseEntity.ok(ApiResponseDto.ok("Login successful", response));
    }

    @Operation(summary = "Get user by ID", tags = {"User Retrieval"})
    @ApiResponse(responseCode = "200", description = "User found",
            content = @Content(schema = @Schema(implementation = UserResponseDto.class)))
    @ApiReadOnlyStandardResponses
    @GetMapping("/{userId}")
    public ResponseEntity<ApiResponseDto<UserResponseDto>> getUser(
            @Parameter(description = "User ID") @PathVariable Long userId) {
        log.info("[UserController] GET /users/{} - Retrieving user", userId);
        UserResponseDto user = userFacade.getById(userId);
        log.debug("[UserController] User found: {}", user);
        return ResponseEntity.ok(ApiResponseDto.ok("User retrieved", user));
    }

    @Operation(summary = "Update user", tags = {"User Management"})
    @ApiResponse(responseCode = "200", description = "User successfully updated",
            content = @Content(schema = @Schema(implementation = UserResponseDto.class)))
    @ApiModificationResponses
    @PutMapping("/{userId}")
    public ResponseEntity<ApiResponseDto<UserResponseDto>> update(
            @Parameter(description = "User ID") @PathVariable Long userId,
            @Valid @RequestBody UserUpdateRequestDto dto) {
        log.info("[UserController] PUT /users/{} - Attempting to update user", userId);
        UserResponseDto updated = userFacade.update(userId, dto);
        log.info("[UserController] User with ID {} successfully updated", userId);
        return ResponseEntity.ok(ApiResponseDto.ok("User updated", updated));
    }

    @Operation(summary = "Delete user by ID", tags = {"User Management"})
    @ApiResponse(responseCode = "204", description = "User successfully deleted")
    @ApiDeleteResponses
    @DeleteMapping("/{userId}")
    public ResponseEntity<Void> delete(
            @Parameter(description = "User ID") @PathVariable Long userId) {
        log.info("[UserController] DELETE /users/{} - Deleting user", userId);
        userFacade.delete(userId);

        log.info("[UserController] User with ID {} successfully deleted", userId);

        return ResponseEntity.noContent().build();
    }
}