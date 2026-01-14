package com.example.backend.stocks.integration;

import com.example.backend.AbstractIntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class StockComparisonIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mvc;

    @BeforeEach
    void setUp() throws Exception {
        // Buy some stocks to set up test portfolio
        mvc.perform(post("/api/trade/buy")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"symbol\": \"yf:NVDA\", \"quantity\": 20}")
                        .with(testUser1()))
                .andExpect(status().isCreated());

        mvc.perform(post("/api/trade/buy")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"symbol\": \"yf:INTC\", \"quantity\": 10}")
                        .with(testUser1()))
                .andExpect(status().isCreated());
    }

    @Test
    void compareStocks_withValidRequest_returnsComparison() throws Exception {
        String requestBody = """
            {
                "identifiers": ["yf:NVDA", "yf:INTC", "yf:AAPL"]
            }
            """;

        mvc.perform(post("/api/stocks/compare")
                        .with(testUser1())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stocks", hasSize(3)))
                .andExpect(jsonPath("$.stocks[*].ticker", containsInAnyOrder("NVDA", "INTC", "AAPL")))
                .andExpect(jsonPath("$.stocks[0].currentPrice", notNullValue()))
                .andExpect(jsonPath("$.stocks[0].sector", notNullValue()))
                .andExpect(jsonPath("$.stocks[0].country", notNullValue()))
                .andExpect(jsonPath("$.winner.bestPerformer", notNullValue()))
                .andExpect(jsonPath("$.winner.highestPrice", notNullValue()))
                .andExpect(jsonPath("$.winner.lowestPrice", notNullValue()));
    }

    @Test
    void compareStocks_showsUserHoldings_forOwnedStocks() throws Exception {
        String requestBody = """
            {
                "identifiers": ["yf:NVDA", "yf:INTC"]
            }
            """;

        mvc.perform(post("/api/stocks/compare")
                        .with(testUser1())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stocks[?(@.ticker == 'NVDA')].userOwns").value(hasItem(true)))
                .andExpect(jsonPath("$.stocks[?(@.ticker == 'NVDA')].userQuantity").value(hasItem(20)))
                .andExpect(jsonPath("$.stocks[?(@.ticker == 'NVDA')].userAverageCost").value(notNullValue()))
                .andExpect(jsonPath("$.stocks[?(@.ticker == 'NVDA')].userCurrentValue").value(notNullValue()))
                .andExpect(jsonPath("$.stocks[?(@.ticker == 'NVDA')].userGainLoss").value(notNullValue()))
                .andExpect(jsonPath("$.stocks[?(@.ticker == 'INTC')].userOwns").value(hasItem(true)))
                .andExpect(jsonPath("$.stocks[?(@.ticker == 'INTC')].userQuantity").value(hasItem(10)));
    }

    @Test
    void compareStocks_showsNotOwned_forNonOwnedStocks() throws Exception {
        String requestBody = """
            {
                "identifiers": ["yf:AAPL", "yf:GOOGL"]
            }
            """;

        mvc.perform(post("/api/stocks/compare")
                        .with(testUser1())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stocks[*].userOwns", everyItem(is(false))))
                .andExpect(jsonPath("$.stocks[*].userQuantity", everyItem(is(0))))
                .andExpect(jsonPath("$.stocks[*].userAverageCost", everyItem(nullValue())))
                .andExpect(jsonPath("$.stocks[*].userCurrentValue", everyItem(nullValue())))
                .andExpect(jsonPath("$.stocks[*].userGainLoss", everyItem(nullValue())));
    }

    @Test
    void compareStocks_withTooFewStocks_returnsBadRequest() throws Exception {
        String requestBody = """
            {
                "identifiers": ["yf:AAPL"]
            }
            """;

        mvc.perform(post("/api/stocks/compare")
                        .with(testUser1())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    void compareStocks_withTooManyStocks_returnsBadRequest() throws Exception {
        String requestBody = """
            {
                "identifiers": ["yf:AAPL", "yf:GOOGL", "yf:MSFT", "yf:NVDA", "yf:INTC", "yf:TSLA"]
            }
            """;

        mvc.perform(post("/api/stocks/compare")
                        .with(testUser1())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    void compareStocks_withEmptyList_returnsBadRequest() throws Exception {
        String requestBody = """
            {
                "identifiers": []
            }
            """;

        mvc.perform(post("/api/stocks/compare")
                        .with(testUser1())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    void compareStocks_calculatesWinners_correctly() throws Exception {
        String requestBody = """
            {
                "identifiers": ["yf:NVDA", "yf:INTC", "yf:AAPL"]
            }
            """;

        mvc.perform(post("/api/stocks/compare")
                        .with(testUser1())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.winner.bestPerformer", notNullValue()))
                .andExpect(jsonPath("$.winner.highestPrice", notNullValue()))
                .andExpect(jsonPath("$.winner.lowestPrice", notNullValue()))
                .andExpect(jsonPath("$.winner.userBestInvestment", notNullValue()));
    }

    @Test
    void compareStocks_withoutAuthentication_returnsUnauthorized() throws Exception {
        String requestBody = """
            {
                "identifiers": ["yf:NVDA", "yf:INTC"]
            }
            """;

        mvc.perform(post("/api/stocks/compare")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isForbidden());
    }

    @Test
    void compareStocks_verifies_userGainLossExists_forOwnedStocks() throws Exception {
        String requestBody = """
            {
                "identifiers": ["yf:NVDA", "yf:INTC"]
            }
            """;

        mvc.perform(post("/api/stocks/compare")
                        .with(testUser1())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stocks[?(@.ticker == 'NVDA')].userGainLoss").exists())
                .andExpect(jsonPath("$.stocks[?(@.ticker == 'NVDA')].userGainLossPercent").exists())
                .andExpect(jsonPath("$.stocks[?(@.ticker == 'INTC')].userGainLoss").exists())
                .andExpect(jsonPath("$.stocks[?(@.ticker == 'INTC')].userGainLossPercent").exists());
    }
}