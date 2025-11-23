package com.example.backend.authentication.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@Schema(description = "Response containing user information")
public class UserResponse {
    @Schema(
            description = "Unique identifier of the user",
            example = "123"
    )
    private Long id;

    @Schema(
            description = "Username of the user",
            example = "john_doe"
    )
    private String username;

    @Schema(
            description = "Cash balance of the user's account",
            example = "1500.75"
    )
    private BigDecimal balance;
}