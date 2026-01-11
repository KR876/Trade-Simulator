package com.example.backend.stocks.integration;

import com.example.backend.AbstractIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class TradeIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void buySellSucceeds() throws Exception {
        mvc.perform(post("/api/trade/buy")
                        .contentType("application/json")
                        .content("{\"symbol\": \"yf:INTC\", \"quantity\": 1}")
                        .with(testUser1()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.quantity").value(1))
                .andExpect(jsonPath("$.message").value("Successfully bought 1 shares of INTC"));

        mvc.perform(post("/api/trade/sell")
                        .contentType("application/json")
                        .content("{\"symbol\": \"yf:INTC\", \"quantity\": 1}")
                        .with(testUser1()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.quantity").value(1))
                .andExpect(jsonPath("$.message").value("Successfully sold 1 shares of INTC"));
    }

    @Test
    void buyFailsInsufficientFunds() throws Exception {
        mvc.perform(post("/api/trade/buy")
                        .contentType("application/json")
                        .content("{\"symbol\": \"yf:INTC\", \"quantity\": 1}")
                        .with(testUser2()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Insufficient funds"));
    }

    @Test
    void buyFailsZeroQuantity() throws Exception {
        mvc.perform(post("/api/trade/buy")
                        .contentType("application/json")
                        .content("{\"symbol\": \"yf:INTC\", \"quantity\": 0}")
                        .with(testUser2()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Quantity must be positive"));
    }

    @Test
    void buyFailsNegativeQuantity() throws Exception {
        mvc.perform(post("/api/trade/buy")
                        .contentType("application/json")
                        .content("{\"symbol\": \"yf:INTC\", \"quantity\": -1}")
                        .with(testUser2()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Quantity must be positive"));
    }

    @Test
    void sellFailsZeroQuantity() throws Exception {
        mvc.perform(post("/api/trade/sell")
                        .contentType("application/json")
                        .content("{\"symbol\": \"yf:INTC\", \"quantity\": 0}")
                        .with(testUser2()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Quantity must be positive"));
    }

    @Test
    void sellFailsNegativeQuantity() throws Exception {
        mvc.perform(post("/api/trade/sell")
                        .contentType("application/json")
                        .content("{\"symbol\": \"yf:INTC\", \"quantity\": -1}")
                        .with(testUser2()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Quantity must be positive"));
    }

    @Test
    void sellFailsNotOwned() throws Exception {
        mvc.perform(post("/api/trade/sell")
                        .contentType("application/json")
                        .content("{\"symbol\": \"yf:AAPL\", \"quantity\": 1}")
                        .with(testUser1()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("You don't own this stock"));
    }


}
