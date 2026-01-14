package com.example.backend.stocks.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Response containing comparison data for multiple stocks")
public class StockComparisonResponse {

    @Schema(description = "List of compared stocks with detailed information")
    private List<ComparedStock> stocks;

    @Schema(description = "Winner analysis - which stock performs best in different categories")
    private ComparisonWinner winner;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ComparisonWinner {

        @Schema(description = "Stock with highest price change percentage", example = "AAPL")
        private String bestPerformer;

        @Schema(description = "Stock with highest current price", example = "GOOGL")
        private String highestPrice;

        @Schema(description = "Stock with lowest current price", example = "MSFT")
        private String lowestPrice;

        @Schema(description = "User's best performing investment (highest gain %)", example = "AAPL")
        private String userBestInvestment;
    }
}