package com.example.backend.stocks.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@AllArgsConstructor
public class PortfolioResponse {
    private List<Holding> holdings;
    private BigDecimal cash;
    private BigDecimal currentInvestmentValue;
    private BigDecimal currentValue; // cash + currentInvestmentValue
    private BigDecimal totalInvested;
    private BigDecimal investmentReturnPercent;
    private BigDecimal portfolioReturnPercent;
}
