package com.example.backend.stocks.dto;

import com.example.backend.finance.dto.StockHistory;
import com.example.backend.finance.dto.StockInfoSimple;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Combines stock information and its historical data")
public class StockInfoAndHistoryDto {
    @Schema(description = "Basic information about the stock")
    public StockInfoSimple info;

    @Schema(description = "Historical data of the stock")
    public StockHistory history;
}
