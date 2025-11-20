package com.example.backend.stocks.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@AllArgsConstructor
@Schema(description = "Represents a user's investment portfolio, including holdings, cash, and performance metrics")
public class PortfolioResponse {
    @Schema(
            description = "List of stock holdings in the portfolio",
            example = "[{\"stockSymbol\":\"AAPL\",\"quantity\":50,\"averagePurchasePrice\":145.50,\"currentPrice\":160.75}]"
    )
    private List<Holding> holdings;

    @Schema(
            description = "Available cash in the portfolio",
            example = "1000.00"
    )
    private BigDecimal cash;

    @Schema(
            description = "Current value of all investments (excluding cash)",
            example = "8037.50"
    )
    private BigDecimal currentInvestmentValue;

    @Schema(
            description = "Total portfolio value including cash and investments",
            example = "9037.50"
    )
    private BigDecimal currentValue;

    @Schema(
            description = "Total amount invested into the portfolio",
            example = "7500.00"
    )
    private BigDecimal totalInvested;

    @Schema(
            description = "Percentage return on invested amount",
            example = "7.83"
    )
    private BigDecimal investmentReturnPercent;

    @Schema(
            description = "Overall portfolio return percentage (including cash)",
            example = "10.50"
    )
    private BigDecimal portfolioReturnPercent;
}
