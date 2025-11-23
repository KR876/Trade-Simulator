package com.example.backend.stocks.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Response after executing a trade operation")
public class TradeResponse {
    @Schema(
            description = "Indicates if the trade was successful",
            example = "true"
    )
    private boolean success;

    @Schema(
            description = "Message providing additional information about the trade",
            example = "Trade executed successfully"
    )
    private String message;

    @Schema(
            description = "Stock identifier involved in the trade",
            example = "r#12345"
    )
    private String stockSymbol;

    @Schema(
            description = "Quantity of shares traded",
            example = "10"
    )
    private Integer quantity;

    @Schema(
            description = "Price per share at which the trade was executed",
            example = "150.75"
    )
    private BigDecimal pricePerShare;

    @Schema(
            description = "Total amount for the trade",
            example = "1507.50"
    )
    private BigDecimal totalAmount;

    @Schema(
            description = "New account balance after the trade",
            example = "8450.25"
    )
    private BigDecimal newBalance;
}