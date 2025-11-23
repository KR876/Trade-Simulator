package com.example.backend.authentication.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@Schema(description = "Response containing authenticated user's information")
public class UserResponse {
    @Schema(
            description = "Unique identifier of the user",
            example = "1"
    )
    private Long id;

    @Schema(
            description = "Username of the authenticated user",
            example = "trader_john"
    )
    private String username;

    @Schema(
            description = "Current cash balance of the user",
            example = "10000.00"
    )
    private BigDecimal balance;
}