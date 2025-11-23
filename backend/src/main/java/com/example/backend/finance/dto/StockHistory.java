package com.example.backend.finance.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "Historical stock data including timestamps and closing prices")
public class StockHistory {
    @Schema(
            description = "List of timestamps for the historical data points",
            example = "[\"2023-01-01T00:00:00Z\", \"2023-01-02T00:00:00Z\"]"
    )
    public List<String> timestamps;

    @Schema(
            description = "List of closing prices corresponding to the timestamps",
            example = "[158.75, 160.00]"
    )
    public List<Float> closePrices;
}
