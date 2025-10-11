package com.example.backend.stocks.dto;

import com.example.backend.finance.dto.StockHistory;
import com.example.backend.finance.dto.StockInfoSimple;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class StockInfoAndHistoryDto {
    public StockInfoSimple info;
    public StockHistory history;
}
