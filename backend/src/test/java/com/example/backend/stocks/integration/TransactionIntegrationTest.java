package com.example.backend.stocks.integration;

import com.example.backend.AbstractIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class TransactionIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void getTransactionHistory() throws Exception {
        mvc.perform(get("/api/transactions").with(testUser2()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].stockSymbol").value("AAPL"))
                .andExpect(jsonPath("$[0].type").value("SELL"))
                .andExpect(jsonPath("$[0].quantity").value(10))
                .andExpect(jsonPath("$[0].pricePerShare").value(150.0))
                .andExpect(jsonPath("$[0].totalAmount").value(1500.0))
                .andExpect(jsonPath("$[0].transactionDate").value("2025-12-02T13:20:00"))
                .andExpect(jsonPath("$[1].stockSymbol").value("AAPL"))
                .andExpect(jsonPath("$[1].type").value("BUY"))
                .andExpect(jsonPath("$[1].quantity").value(10))
                .andExpect(jsonPath("$[1].pricePerShare").value(100.0))
                .andExpect(jsonPath("$[1].totalAmount").value(1000.0))
                .andExpect(jsonPath("$[1].transactionDate").value("2025-12-01T12:43:00"));
    }

    @Test
    void newTransactionsGetsListed() throws Exception {
        mvc.perform(post("/api/trade/buy")
                        .contentType("application/json")
                        .content("{\"symbol\": \"yf:INTC\", \"quantity\": 1}")
                        .with(testUser1()))
                .andExpect(status().isCreated());

        mvc.perform(post("/api/trade/sell")
                        .contentType("application/json")
                        .content("{\"symbol\": \"yf:INTC\", \"quantity\": 1}")
                        .with(testUser1()))
                .andExpect(status().isCreated());

        mvc.perform(get("/api/transactions").with(testUser1()))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].stockSymbol").value("INTC"))
                .andExpect(jsonPath("$[0].type").value("SELL"))
                .andExpect(jsonPath("$[0].quantity").value(1))
                .andExpect(jsonPath("$[1].stockSymbol").value("INTC"))
                .andExpect(jsonPath("$[1].type").value("BUY"))
                .andExpect(jsonPath("$[1].quantity").value(1));
    }

    @Test
    void getTradeStatistics_returnsStatistics() throws Exception {
        // Create trades (same pattern as newTransactionsGetsListed)
        mvc.perform(post("/api/trade/buy")
                        .contentType("application/json")
                        .content("{\"symbol\": \"yf:INTC\", \"quantity\": 1}")
                        .with(testUser3()))
                .andExpect(status().isCreated());

        mvc.perform(post("/api/trade/sell")
                        .contentType("application/json")
                        .content("{\"symbol\": \"yf:INTC\", \"quantity\": 1}")
                        .with(testUser3()))
                .andExpect(status().isCreated());

        // Check statistics
        mvc.perform(get("/api/transactions/statistics").with(testUser3()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalTrades").value(2))
                .andExpect(jsonPath("$.buyTrades").value(1))
                .andExpect(jsonPath("$.sellTrades").value(1));
    }

    @Test
    void getTradeStatistics_withoutAuthentication_returnsForbidden() throws Exception {
        mvc.perform(get("/api/transactions/statistics"))
                .andExpect(status().isForbidden());
    }
}
