package com.example.backend.stocks.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "Request to add or remove a stock from the user's watchlist")
public class WatchlistRequest {

    @Schema(
            description = "Stock symbol (ticker) to be added or removed from the watchlist",
            example = "yf:AAPL"
    )
    @NotBlank(message = "Stock symbol cannot be empty")
    private String stockSymbol;
}
