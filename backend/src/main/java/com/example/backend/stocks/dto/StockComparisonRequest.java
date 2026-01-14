package com.example.backend.stocks.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "Request to compare multiple stocks")
public class StockComparisonRequest {

    @NotEmpty(message = "At least one stock identifier is required")
    @Size(min = 2, max = 5, message = "Must compare between 2 and 5 stocks")
    @Schema(
            description = "List of stock identifiers to compare",
            example = "[\"yf:AAPL\", \"yf:GOOGL\", \"yf:MSFT\"]"
    )
    private List<String> identifiers;
}