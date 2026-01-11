package com.example.backend.admin.integration;

import com.example.backend.AbstractIntegrationTest;
import com.example.backend.TestService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AdminIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private TestService testService;

    @Test
    void historyComputeNoTokenBadRequest() throws Exception {
        mvc.perform(post("/api/admin/portfolio/history/compute"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void leaderboardComputeNoTokenBadRequest() throws Exception {
        mvc.perform(post("/api/admin/leaderboard/compute"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void historyComputeWrongTokenUnauthorized() throws Exception {
        mvc.perform(post("/api/admin/portfolio/history/compute").header("Admin-Token", "wrongtoken"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void leaderboardComputeWrongTokenUnauthorized() throws Exception {
        mvc.perform(post("/api/admin/leaderboard/compute").header("Admin-Token", "wrongtoken"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void historyCompute() throws Exception {
        testService.clearPortfolioValueHistory();

        mvc.perform(post("/api/admin/portfolio/history/compute").header("Admin-Token", "testadmintoken"))
                .andExpect(status().isNoContent());

        var entries = testService.getTodayPortfolioValueHistory();
        boolean containsUser1 = false;
        boolean containsUser2 = false;
        for (var entry : entries) {
            if (entry.getUser().getUsername().equals("testuser1")) {
                containsUser1 = true;
            } else if (entry.getUser().getUsername().equals("testuser2")) {
                containsUser2 = true;
            }
        }
        assertTrue(containsUser1, "PortfolioValueHistory should contain entry for testuser1");
        assertTrue(containsUser2, "PortfolioValueHistory should contain entry for testuser2");
    }

    @Test
    void leaderboardCompute() throws Exception {
        testService.setupPortfolioValueHistory();

        mvc.perform(post("/api/admin/leaderboard/compute").header("Admin-Token", "testadmintoken"))
                .andExpect(status().isNoContent());

        mvc.perform(get("/api/public/leaderboard/change-1d")
                        .param("page", "1")
                        .param("limit", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalEntries").value(2))
                .andExpect(jsonPath("$.totalPages").value(1))
                .andExpect(jsonPath("$.entries[0].rank").value(1))
                .andExpect(jsonPath("$.entries[0].username").value("testuser2"))
                .andExpect(jsonPath("$.entries[0].changePercent").value(7.14))
                .andExpect(jsonPath("$.entries[1].rank").value(2))
                .andExpect(jsonPath("$.entries[1].username").value("testuser1"))
                .andExpect(jsonPath("$.entries[1].changePercent").value(5.26));

        mvc.perform(get("/api/public/leaderboard/change-7d")
                        .param("page", "1")
                        .param("limit", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalEntries").value(2))
                .andExpect(jsonPath("$.totalPages").value(1))
                .andExpect(jsonPath("$.entries[0].rank").value(1))
                .andExpect(jsonPath("$.entries[0].username").value("testuser2"))
                .andExpect(jsonPath("$.entries[0].changePercent").value(36.36))
                .andExpect(jsonPath("$.entries[1].rank").value(2))
                .andExpect(jsonPath("$.entries[1].username").value("testuser1"))
                .andExpect(jsonPath("$.entries[1].changePercent").value(25.00));

        mvc.perform(get("/api/public/leaderboard/change-30d")
                        .param("page", "1")
                        .param("limit", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalEntries").value(2))
                .andExpect(jsonPath("$.totalPages").value(1))
                .andExpect(jsonPath("$.entries[0].rank").value(1))
                .andExpect(jsonPath("$.entries[0].username").value("testuser2"))
                .andExpect(jsonPath("$.entries[0].changePercent").value(200.00))
                .andExpect(jsonPath("$.entries[1].rank").value(2))
                .andExpect(jsonPath("$.entries[1].username").value("testuser1"))
                .andExpect(jsonPath("$.entries[1].changePercent").value(100.00));
    }
}
