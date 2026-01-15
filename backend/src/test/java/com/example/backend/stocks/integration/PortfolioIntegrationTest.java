package com.example.backend.stocks.integration;

import com.example.backend.AbstractIntegrationTest;
import com.example.backend.TestService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.MediaType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.ZoneOffset;

import static org.hamcrest.Matchers.closeTo;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class PortfolioIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private TestService testService;

    @Test
    void buySellAffectsPortfolio() throws Exception {
        mvc.perform(post("/api/trade/buy")
                        .contentType("application/json")
                        .content("{\"symbol\": \"yf:INTC\", \"quantity\": 1}")
                        .with(testUser1()))
                .andExpect(status().isCreated());

        mvc.perform(get("/api/portfolio")
                        .with(testUser1()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.holdings[?(@.stockSymbol == 'INTC')].quantity").value(1));

        mvc.perform(post("/api/trade/sell")
                        .contentType("application/json")
                        .content("{\"symbol\": \"yf:INTC\", \"quantity\": 1}")
                        .with(testUser1()))
                .andExpect(status().isCreated());

        mvc.perform(get("/api/portfolio")
                        .with(testUser1()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.holdings[?(@.stockSymbol == 'INTC')]").doesNotExist())
                .andExpect(jsonPath("$.currentInvestmentValue").value(0))
                .andExpect(jsonPath("$.totalInvested").value(0));
    }

    @Test
    void getPortfolioValueHistory() throws Exception {
        LocalDate computeDate = LocalDate.now(ZoneOffset.UTC).minusDays(1);
        LocalDate date1d = computeDate.minusDays(1);
        LocalDate date7d = computeDate.minusDays(7);
        LocalDate date30d = computeDate.minusDays(30);
        testService.setupPortfolioValueHistory();

        mvc.perform(get("/api/portfolio/history")
                        .with(testUser2()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dates.length()").value(4))
                .andExpect(jsonPath("$.dates[0]").value(date30d.toString()))
                .andExpect(jsonPath("$.dates[1]").value(date7d.toString()))
                .andExpect(jsonPath("$.dates[2]").value(date1d.toString()))
                .andExpect(jsonPath("$.dates[3]").value(computeDate.toString()))
                .andExpect(jsonPath("$.values.length()").value(4))
                .andExpect(jsonPath("$.values[0]").value(250.00))
                .andExpect(jsonPath("$.values[1]").value(550.00))
                .andExpect(jsonPath("$.values[2]").value(700.00))
                .andExpect(jsonPath("$.values[3]").value(750.00));
    }

    @Test
    void getPortfolioMetrics_returnsMetricsForUser() throws Exception {
        // Setup portfolio with values
        testService.setupPortfolioValueHistory();

        mvc.perform(get("/api/portfolio/metrics")
                        .with(testUser1()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.averageDailyGrowth")
                        .value(closeTo(0.25992105, 1e-6)))
                .andExpect(jsonPath("$.volatility")
                        .value(closeTo(0.2851777013, 1e-6)))
                .andExpect(jsonPath("$.sharpeRatio")
                        .value(closeTo(0.9815802957, 1e-6)));
    }
}
