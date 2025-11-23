package com.example.backend.stocks.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@AllArgsConstructor
@Schema(description = "Represents the history of user's investment portfolio over time")
public class PortfolioHistoryResponse {
    @Schema(
            description = "List of dates corresponding to the portfolio values",
            example = "[\"2024-01-01\",\"2024-01-02\"]"
    )
    private List<LocalDate> dates;

    @Schema(
            description = "Total portfolio values at the corresponding dates",
            example = "[1000.00, 1025.50]"
    )
    private List<BigDecimal> values;
}
