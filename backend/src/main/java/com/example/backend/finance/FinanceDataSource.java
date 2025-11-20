package com.example.backend.finance;

import com.example.backend.finance.dto.StockHistory;
import com.example.backend.finance.dto.StockInfoExtended;
import com.example.backend.finance.dto.StockInfoSimple;

import java.util.List;

public interface FinanceDataSource {
    List<StockInfoSimple> searchStocks(String query);

    List<StockInfoSimple> getPopularStocks();

    StockInfoSimple getStockInfo(String identifier);

    StockInfoExtended getStockInfoExtended(String identifier);

    StockHistory getStockHistory(String identifier);
}
