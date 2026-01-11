package com.example.backend.stocks.integration;

import com.example.backend.AbstractIntegrationTest;
import com.example.backend.TestService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class LeaderboardIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private TestService testService;

    @Test
    void getLeaderboardChange1D() throws Exception {
        testService.setupLeaderboardData();
        mvc.perform(get("/api/public/leaderboard/change-1d")
                        .param("page", "1")
                        .param("limit", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalEntries").value(2))
                .andExpect(jsonPath("$.totalPages").value(1))
                .andExpect(jsonPath("$.entries[0].rank").value(1))
                .andExpect(jsonPath("$.entries[0].username").value("testuser1"))
                .andExpect(jsonPath("$.entries[0].changePercent").value(5.0))
                .andExpect(jsonPath("$.entries[1].rank").value(2))
                .andExpect(jsonPath("$.entries[1].username").value("testuser2"))
                .andExpect(jsonPath("$.entries[1].changePercent").value(3.0));
    }

    @Test
    void getLeaderboardChange7D() throws Exception {
        testService.setupLeaderboardData();
        mvc.perform(get("/api/public/leaderboard/change-7d")
                        .param("page", "1")
                        .param("limit", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalEntries").value(2))
                .andExpect(jsonPath("$.totalPages").value(1))
                .andExpect(jsonPath("$.entries[0].rank").value(1))
                .andExpect(jsonPath("$.entries[0].username").value("testuser2"))
                .andExpect(jsonPath("$.entries[0].changePercent").value(15.0))
                .andExpect(jsonPath("$.entries[1].rank").value(2))
                .andExpect(jsonPath("$.entries[1].username").value("testuser1"))
                .andExpect(jsonPath("$.entries[1].changePercent").value(10.0));
    }

    @Test
    void getLeaderboardChange30D() throws Exception {
        testService.setupLeaderboardData();
        mvc.perform(get("/api/public/leaderboard/change-30d")
                        .param("page", "1")
                        .param("limit", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalEntries").value(2))
                .andExpect(jsonPath("$.totalPages").value(1))
                .andExpect(jsonPath("$.entries[0].rank").value(1))
                .andExpect(jsonPath("$.entries[0].username").value("testuser1"))
                .andExpect(jsonPath("$.entries[0].changePercent").value(50.0))
                .andExpect(jsonPath("$.entries[1].rank").value(2))
                .andExpect(jsonPath("$.entries[1].username").value("testuser2"))
                .andExpect(jsonPath("$.entries[1].changePercent").value(30.0));
    }

    @Test
    void getLeaderboardBadType() throws Exception {
        mvc.perform(get("/api/public/leaderboard/something")
                        .param("page", "1")
                        .param("limit", "10"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Unknown leaderboard type: something"));
    }

    @Test
    void getLeaderboardBadPage() throws Exception {
        mvc.perform(get("/api/public/leaderboard/change-30d")
                        .param("page", "0")
                        .param("limit", "10"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Invalid page size or page number"));
    }

    @Test
    void getLeaderboardBadLimit() throws Exception {
        mvc.perform(get("/api/public/leaderboard/change-30d")
                        .param("page", "1")
                        .param("limit", "0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Invalid page size or page number"));
    }

    @Test
    void getLeaderboardHighLimit() throws Exception {
        mvc.perform(get("/api/public/leaderboard/change-30d")
                        .param("page", "1")
                        .param("limit", "1000"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Page size too large"));
    }

}
