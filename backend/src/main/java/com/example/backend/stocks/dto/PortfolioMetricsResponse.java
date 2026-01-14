package com.example.backend.stocks.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "Response containing key portfolio metrics")
public class PortfolioMetricsResponse {
    @Schema(description = "Average daily growth of the portfolio over the last 30 days.", example = "0.0025")
    private Double averageDailyGrowth;

    @Schema(description = "Volatility of the portfolio over the last 30 days.", example = "0.015")
    private Double volatility;

    @Schema(description = "Sharpe ratio of the portfolio over the last 30 days.", example = "1.2")
    private Double sharpeRatio;
}
