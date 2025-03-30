package cz.fi.muni.pa165.user.rest;

import cz.fi.muni.pa165.user.api.dto.UserDto;
import cz.fi.muni.pa165.user.api.dto.UserLoginDto;
import cz.fi.muni.pa165.user.api.dto.UserLoginResponseDto;
import cz.fi.muni.pa165.user.api.dto.UserResponseDto;
import cz.fi.muni.pa165.user.facade.UserFacade;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/users")
@Tag(name = "User API", description = "Operations related to user management")
public class UserController {

    private static final Logger log = LoggerFactory.getLogger(UserController.class);
    private final UserFacade userFacade;

    public UserController(UserFacade userFacade) {
        this.userFacade = userFacade;
    }

    @Operation(summary = "Register a new user")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "User successfully registered"),
            @ApiResponse(responseCode = "409", description = "User with the given email or username already exists"),
            @ApiResponse(responseCode = "400", description = "Invalid request body")
    })
    @PostMapping("/register")
    public ResponseEntity<UserResponseDto> register(@Valid @RequestBody UserDto dto) {
        log.info("[UserController] POST /users/register - Attempt to register user with email: {}", dto.getEmail());
        UserResponseDto response = userFacade.register(dto);
        log.info("[UserController] User registered successfully with ID: {}", response.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "Login with email and password")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Login successful"),
            @ApiResponse(responseCode = "401", description = "Invalid credentials")
    })
    @PostMapping("/login")
    public ResponseEntity<UserLoginResponseDto> login(@Valid @RequestBody UserLoginDto dto) {
        log.info("[UserController] POST /users/login - Login attempt for email: {}", dto.getEmail());
        if (userFacade.authenticate(dto)) {
            log.info("[UserController] Login successful for user: {}", dto.getEmail());
            UserLoginResponseDto response = new UserLoginResponseDto("Login successful", dto.getEmail());
            return ResponseEntity.ok(response);
        } else {
            log.warn("[UserController] Login failed for user: {}", dto.getEmail());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }

    @Operation(summary = "Get user by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User found"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    @GetMapping("/{userId}")
    public ResponseEntity<UserResponseDto> getUser(@Parameter(description = "User ID") @PathVariable UUID userId) {
        log.info("[UserController] GET /users/{} - Retrieving user", userId);
        UserResponseDto user = userFacade.getById(userId);
        log.debug("[UserController] User found: {}", user);
        return ResponseEntity.ok(user);
    }

    @Operation(summary = "Update user")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User successfully updated"),
            @ApiResponse(responseCode = "404", description = "User not found"),
            @ApiResponse(responseCode = "400", description = "Invalid request body")
    })
    @PutMapping("/{userId}")
    public ResponseEntity<UserResponseDto> update(@Parameter(description = "User ID") @PathVariable UUID userId,
                                                  @Valid @RequestBody UserDto dto) {
        log.info("[UserController] PUT /users/{} - Attempting to update user", userId);
        UserResponseDto updated = userFacade.update(userId, dto);
        log.info("[UserController] User with ID {} successfully updated", userId);
        return ResponseEntity.ok(updated);
    }
}