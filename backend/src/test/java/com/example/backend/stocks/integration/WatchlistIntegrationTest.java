package com.example.backend.stocks.integration;

import com.example.backend.AbstractIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class WatchlistIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void getWatchlist() throws Exception {
        mvc.perform(get("/api/watchlist").with(testUser1()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[?(@.ticker == 'AAPL')]").exists())
                .andExpect(jsonPath("$[?(@.ticker == 'INTC')]").exists());
    }

    @Test
    void addWatchlist() throws Exception {
        mvc.perform(post("/api/watchlist")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"stockSymbol\": \"yf:AAPL\"}")
                        .with(testUser2()))
                .andExpect(status().isCreated());

        mvc.perform(get("/api/watchlist").with(testUser2()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.ticker == 'AAPL')]").exists());
    }

    @Test
    void removeWatchlist() throws Exception {
        mvc.perform(get("/api/watchlist")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"stockSymbol\": \"yf:AAPL\"}")
                        .with(testUser2()))
                .andExpect(status().isOk());

        mvc.perform(delete("/api/watchlist")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"stockSymbol\": \"yf:AAPL\"}")
                        .with(testUser2()))
                .andExpect(status().isOk());

        mvc.perform(get("/api/watchlist").with(testUser2()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.ticker == 'AAPL')]").doesNotExist());
    }

}
