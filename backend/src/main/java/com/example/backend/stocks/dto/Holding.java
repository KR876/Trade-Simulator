package com.example.backend.stocks.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Represents a stock holding in the user's portfolio")
public class Holding {

    @Schema(
            description = "Stock symbol (ticker) of the holding",
            example = "AAPL"
    )
    private String stockSymbol;

    @Schema(
            description = "Full name of the stock",
            example = "Apple Inc."
    )
    private String stockName;

    @Schema(
            description = "Sector to which the stock belongs",
            example = "Technology"
    )
    private String sector;

    @Schema(
            description = "Country where the stock is listed or headquartered",
            example = "USA"
    )
    private String country;

    @Schema(
            description = "Number of shares owned",
            example = "50"
    )
    private Integer quantity;

    @Schema(
            description = "Average price at which the shares were purchased",
            example = "145.50"
    )
    private BigDecimal averagePurchasePrice;

    @Schema(
            description = "Current market price of the stock",
            example = "160.75"
    )
    private BigDecimal currentPrice;

}
