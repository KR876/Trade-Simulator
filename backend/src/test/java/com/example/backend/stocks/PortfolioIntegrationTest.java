package com.example.backend.stocks;

import com.example.backend.AbstractIntegrationTest;
import com.example.backend.authentication.model.User;
import com.example.backend.stocks.model.PortfolioValueHistory;
import com.example.backend.stocks.repository.PortfolioValueHistoryRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;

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
    private PortfolioValueHistoryRepository portfolioValueHistoryRepository;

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
        LocalDate thirtyOneDaysAgo = LocalDate.now(ZoneOffset.UTC).minusDays(31);
        LocalDate fourteenDaysAgo = LocalDate.now(ZoneOffset.UTC).minusDays(14);
        LocalDate yesterday = LocalDate.now(ZoneOffset.UTC).minusDays(1);

        var user = User.builder().id(2L).build();
        var entries = List.of(
                new PortfolioValueHistory(user, LocalDate.of(2024, 1, 1), BigDecimal.valueOf(1000.00)),
                new PortfolioValueHistory(user, thirtyOneDaysAgo, BigDecimal.valueOf(1100.00)),
                new PortfolioValueHistory(user, fourteenDaysAgo, BigDecimal.valueOf(1200.00)),
                new PortfolioValueHistory(user, yesterday, BigDecimal.valueOf(1300.00))
        );
        portfolioValueHistoryRepository.saveAll(entries);

        try {
            mvc.perform(get("/api/portfolio/history")
                            .with(testUser2()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.dates.length()").value(3))
                    .andExpect(jsonPath("$.dates[0]").value(thirtyOneDaysAgo.toString()))
                    .andExpect(jsonPath("$.dates[1]").value(fourteenDaysAgo.toString()))
                    .andExpect(jsonPath("$.dates[2]").value(yesterday.toString()))
                    .andExpect(jsonPath("$.values.length()").value(3))
                    .andExpect(jsonPath("$.values[0]").value(1100.00))
                    .andExpect(jsonPath("$.values[1]").value(1200.00))
                    .andExpect(jsonPath("$.values[2]").value(1300.00));
        } finally {
            portfolioValueHistoryRepository.deleteAll(entries);
        }
    }

}
