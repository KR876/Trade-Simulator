package com.example.backend.stocks.service;

import com.example.backend.finance.FinanceDataSource;
import com.example.backend.finance.dto.StockHistory;
import com.example.backend.finance.dto.StockInfoSimple;
import com.example.backend.stocks.dto.StockInfoAndHistoryDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class StockService {
    private final FinanceDataSource dataSource;

    public List<StockInfoSimple> searchStocks(String query) {
        if (query.length() < 3) {
            throw new IllegalArgumentException("Query must be at least 3 characters long");
        }

        return dataSource.searchStocks(query);
    }

    public List<StockInfoSimple> getPopularStocks() {
        return dataSource.getPopularStocks();
    }

    public StockInfoAndHistoryDto getStockHistory(String identifier) {
        StockInfoSimple stockInfo = dataSource.getStockInfo(identifier);
        StockHistory stockHistory = dataSource.getStockHistory(identifier);
        return new StockInfoAndHistoryDto(stockInfo, stockHistory);
    }
}
