package com.example.backend.shared.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.Instant;

@Data
@AllArgsConstructor
@Schema(name = "ErrorResponse", description = "Standard error response")
public class ErrorResponse {
    @Schema(description = "HTTP status code of the error", example = "400")
    private int status;

    @Schema(description = "Error message describing what went wrong", example = "Username cannot be empty")
    private String message;

    @Schema(description = "Timestamp when the error occurred", example = "2025-11-18T12:34:56.789Z")
    private Instant timestamp;
}
