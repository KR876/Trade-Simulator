package com.example.backend.stocks.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Detailed comparison data for a single stock")
public class ComparedStock {

    @Schema(description = "Stock identifier", example = "yf:AAPL")
    private String identifier;

    @Schema(description = "Stock ticker symbol", example = "AAPL")
    private String ticker;

    @Schema(description = "Company name", example = "Apple Inc.")
    private String name;

    @Schema(description = "Current market price", example = "180.50")
    private Float currentPrice;

    @Schema(description = "Price change percentage", example = "2.3")
    private Float changePercent;

    @Schema(description = "Absolute price change", example = "4.12")
    private Float change;

    @Schema(description = "Stock sector", example = "Technology")
    private String sector;

    @Schema(description = "Country of origin", example = "USA")
    private String country;

    @Schema(description = "Whether the user owns this stock", example = "true")
    private boolean userOwns;

    @Schema(description = "Quantity owned by user (0 if not owned)", example = "100")
    private Integer userQuantity;

    @Schema(description = "User's average purchase price (null if not owned)", example = "175.00")
    private BigDecimal userAverageCost;

    @Schema(description = "User's current value of holdings (null if not owned)", example = "18050.00")
    private BigDecimal userCurrentValue;

    @Schema(description = "User's gain/loss amount (null if not owned)", example = "550.00")
    private BigDecimal userGainLoss;

    @Schema(description = "User's gain/loss percentage (null if not owned)", example = "3.14")
    private BigDecimal userGainLossPercent;
}