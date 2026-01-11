package com.example.backend.stocks.integration;

import com.example.backend.AbstractIntegrationTest;
import com.example.backend.finance.dto.StockInfoSimple;
import com.example.backend.stocks.dto.StockInfoAndHistoryDto;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class StocksIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void searchName() throws Exception {
        mvc.perform(get("/api/public/stocks/search")
                        .param("q", "Apple"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.identifier == 'yf:AAPL')]").exists())
                .andExpect(jsonPath("$[?(@.identifier == 'yf:AAPL')].ticker").value("AAPL"))
                .andExpect(jsonPath("$[?(@.identifier == 'yf:AAPL')].name").value("Apple Inc."));
    }

    @Test
    void searchTicker() throws Exception {
        mvc.perform(get("/api/public/stocks/search")
                        .param("q", "AAPL"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.identifier == 'yf:AAPL')]").exists())
                .andExpect(jsonPath("$[?(@.identifier == 'yf:AAPL')].ticker").value("AAPL"))
                .andExpect(jsonPath("$[?(@.identifier == 'yf:AAPL')].name").value("Apple Inc."));
    }

    @Test
    void searchEmptyQueryFails() throws Exception {
        mvc.perform(get("/api/public/stocks/search")
                        .param("q", ""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Query must be at least 3 characters long"));
    }

    @Test
    void searchShortQueryFails() throws Exception {
        mvc.perform(get("/api/public/stocks/search")
                        .param("q", "Ap"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Query must be at least 3 characters long"));
    }

    @Test
    void getPopularStocks() throws Exception {
        MvcResult result = mvc.perform(get("/api/public/stocks/popular"))
                .andExpect(status().isOk())
                .andReturn();

        String content = result.getResponse().getContentAsString();
        List<StockInfoSimple> stocks = new ObjectMapper().readValue(content, new TypeReference<List<StockInfoSimple>>() {
        });

        assertTrue(stocks.size() >= 5, "Expected at least 5 popular stocks");
        Set<String> uniqueIds = new HashSet<>();
        Set<String> uniqueTickers = new HashSet<>();
        for (StockInfoSimple stock : stocks) {
            assertTrue(uniqueIds.add(stock.getIdentifier()), "Duplicate identifier found: " + stock.getIdentifier());
            assertTrue(uniqueTickers.add(stock.getTicker()), "Duplicate ticker found: " + stock.getTicker());

            assertNotNull(stock.getMarketPrice());
            assertTrue(stock.getMarketPrice() > 0, "Market price should be greater than 0 for stock: " + stock.getIdentifier());
            assertNotNull(stock.getChangePercent());
            assertNotNull(stock.getChange());
        }

    }

    @Test
    void getStockHistory() throws Exception {
        MvcResult result = mvc.perform(get("/api/public/stocks/history/yf:AAPL"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.identifier").value("yf:AAPL"))
                .andExpect(jsonPath("$.info.ticker").value("AAPL"))
                .andExpect(jsonPath("$.info.name").value("Apple Inc."))
                .andReturn();

        String content = result.getResponse().getContentAsString();
        ObjectMapper objectMapper = new ObjectMapper();
        StockInfoAndHistoryDto dto = objectMapper.readValue(content, StockInfoAndHistoryDto.class);

        assertNotNull(dto.getHistory());
        assertNotNull(dto.getHistory().getTimestamps());
        assertNotNull(dto.getHistory().getClosePrices());
        assertTrue(dto.getHistory().getTimestamps().size() >= 14, "Expected at least 14 days of historical data");
        assertTrue(dto.getHistory().getClosePrices().size() >= 14, "Expected at least 14 days of historical data");
    }
}
