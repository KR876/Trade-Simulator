package com.example.backend.stocks.dto;

import com.example.backend.stocks.model.TransactionType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@Schema(description = "Response containing details of a single transaction")
public class TransactionHistoryResponse {
    @Schema(
            description = "Unique identifier of the transaction",
            example = "1"
    )
    private Long id;

    @Schema(
            description = "Stock symbol involved in the transaction",
            example = "AAPL"
    )
    private String stockSymbol;

    @Schema(
            description = "Type of transaction (BUY or SELL)",
            example = "BUY"
    )
    private TransactionType type;

    @Schema(
            description = "Quantity of shares traded",
            example = "10"
    )
    private Integer quantity;

    @Schema(
            description = "Price per share at the time of transaction",
            example = "150.75"
    )
    private BigDecimal pricePerShare;

    @Schema(
            description = "Total amount of the transaction",
            example = "1507.50"
    )
    private BigDecimal totalAmount;

    @Schema(
            description = "Date and time when the transaction occurred",
            example = "2025-11-23T14:30:00"
    )
    private LocalDateTime transactionDate;
}