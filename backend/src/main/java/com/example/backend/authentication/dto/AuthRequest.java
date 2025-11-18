package com.example.backend.authentication.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "Authentication request containing user credentials")
public class AuthRequest {

    @Schema(
            description = "Unique username for login or registration (min 6 characters required)",
            example = "john_doe"
    )
    @NotBlank(message = "Username cannot be empty")
    @Size(min = 6, message = "Username must be at least 6 characters long")
    private String username;

    @Schema(
            description = "User password (min 6 characters required)",
            example = "password123"
    )
    @NotBlank(message = "Password cannot be empty")
    @Size(min = 6, message = "Password must be at least 6 characters long")
    private String password;
}
