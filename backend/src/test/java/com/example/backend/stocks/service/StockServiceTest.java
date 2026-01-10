package com.example.backend.stocks.service;

import com.example.backend.finance.FinanceDataSource;
import com.example.backend.finance.dto.StockHistory;
import com.example.backend.finance.dto.StockInfoSimple;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class StockServiceTest {
    @Mock
    private FinanceDataSource financeDataSource;

    @InjectMocks
    private StockService stockService;

    @Test
    void searchStocks() {
        StockInfoSimple aaplStock = new StockInfoSimple();
        aaplStock.setIdentifier("yf:AAPL");
        aaplStock.setTicker("AAPL");
        aaplStock.setName("Apple Inc.");
        aaplStock.setMarketPrice(150.0f);

        // given
        given(financeDataSource.searchStocks("Apple"))
                .willReturn(List.of(aaplStock));

        // when
        List<StockInfoSimple> results = stockService.searchStocks("Apple");

        // then
        verify(financeDataSource).searchStocks("Apple");
        assertNotNull(results);
        assertEquals(1, results.size());
        assertEquals(aaplStock, results.getFirst());
    }

    @Test
    void searchStocksQueryTooShort() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            stockService.searchStocks("Ap");
        });
        assertEquals("Query must be at least 3 characters long", exception.getMessage());
    }

    @Test
    void getPopularStocks() {
        StockInfoSimple aaplStock = new StockInfoSimple();
        aaplStock.setIdentifier("yf:AAPL");
        aaplStock.setTicker("AAPL");
        aaplStock.setName("Apple Inc.");
        aaplStock.setMarketPrice(150.0f);

        // given
        given(financeDataSource.getPopularStocks())
                .willReturn(List.of(aaplStock));

        // when
        List<StockInfoSimple> results = stockService.getPopularStocks();

        // then
        verify(financeDataSource).getPopularStocks();
        assertNotNull(results);
        assertEquals(1, results.size());
        assertEquals(aaplStock, results.getFirst());
    }

    @Test
    void getStockHistory() {
        StockInfoSimple aaplStock = new StockInfoSimple();
        aaplStock.setIdentifier("yf:AAPL");
        aaplStock.setTicker("AAPL");
        aaplStock.setName("Apple Inc.");
        aaplStock.setMarketPrice(150.0f);

        StockHistory aaplHistory = new StockHistory();
        aaplHistory.setTimestamps(List.of("2023-01-01T00:00:00Z", "2023-01-02T00:00:00Z"));
        aaplHistory.setClosePrices(List.of(158.75f, 160.00f));

        // given
        given(financeDataSource.getStockInfo("AAPL"))
                .willReturn(aaplStock);
        given(financeDataSource.getStockHistory("AAPL"))
                .willReturn(aaplHistory);

        // when
        var result = stockService.getStockHistory("AAPL");

        // then
        verify(financeDataSource).getStockInfo("AAPL");
        verify(financeDataSource).getStockHistory("AAPL");

        assertNotNull(result);
        assertEquals(aaplStock, result.getInfo());
        assertEquals(aaplHistory, result.getHistory());
    }
}