package com.example.backend.stocks.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request to trade a stock with specified symbol and quantity")
public class TradeRequest {
    @Schema(
            description = "Unique identifier of the stock to trade",
            example = "r#12345"
    )
    private String symbol;

    @Schema(
            description = "Quantity of shares to trade",
            example = "10"
    )
    private Integer quantity;
}
