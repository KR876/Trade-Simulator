package com.example.backend.stocks.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TradeStatisticsResponse {
    private int totalTrades;
    private int buyTrades;
    private int sellTrades;

    private int profitableTrades;
    private int unprofitableTrades;

    private BigDecimal totalProfit;
    private BigDecimal totalLoss;
    private BigDecimal netProfitLoss;

    private BigDecimal winRate; // profitableTrades / (profitableTrades + unprofitableTrades) * 100
    private BigDecimal averageProfit;
    private BigDecimal averageLoss;

    private BigDecimal totalVolumeTraded;
    private String mostTradedStock;
    private int mostTradedStockCount;
}