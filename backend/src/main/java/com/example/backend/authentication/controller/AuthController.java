package com.example.backend.authentication.controller;

import com.example.backend.authentication.dto.AuthRequest;
import com.example.backend.authentication.dto.AuthResponse;
import com.example.backend.authentication.service.AuthService;
import com.example.backend.shared.dto.ErrorResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/public/")
@Tag(name = "Authentication", description = "Authenticate users")
public class AuthController {
    private final AuthService authService;

    @Operation(
            summary = "Register a new user",
            description = "Creates a new user account with the provided username and password."
    )
    @ApiResponse(responseCode = "201", description = "User registered successfully")
    @ApiResponse(
            responseCode = "400",
            description = "Invalid request",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
    )
    @ApiResponse(
            responseCode = "409",
            description = "Username already exists",
            content = @Content(schema = @Schema(ref = "#/components/schemas/ErrorResponse"))
    )
    @PostMapping("signup")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse signup(@Valid @RequestBody AuthRequest request) {
        return authService.signup(request.getUsername(), request.getPassword());
    }

    @Operation(
            summary = "Authenticate user",
            description = "Authenticates a user and returns a JWT authentication token."
    )
    @ApiResponse(responseCode = "200", description = "Login successful")
    @ApiResponse(
            responseCode = "401",
            description = "Invalid username or password",
            content = @Content(schema = @Schema(ref = "#/components/schemas/ErrorResponse"))
    )
    @PostMapping("login")
    public AuthResponse login(@Valid @RequestBody AuthRequest request) {
        return authService.login(request.getUsername(), request.getPassword());
    }
}
