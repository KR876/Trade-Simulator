package com.example.backend.finance.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "Simple stock information including identifier, ticker, name, market price, and price changes")
public class StockInfoSimple {
    @Schema(
            description = "Unique identifier for the stock",
            example = "r#123"
    )
    public String identifier;

    @Schema(
            description = "Ticker symbol of the stock",
            example = "AAPL"
    )
    public String ticker;

    @Schema(
            description = "Name of the company or stock",
            example = "Apple Inc."
    )
    public String name;

    @Schema(
            description = "Current market price of the stock",
            example = "160.75"
    )
    public Float marketPrice;

    @Schema(
            description = "Absolute change in stock price",
            example = "2.50"
    )
    public Float change;

    @Schema(
            description = "Percentage change in stock price",
            example = "1.58"
    )
    public Float changePercent;
}
