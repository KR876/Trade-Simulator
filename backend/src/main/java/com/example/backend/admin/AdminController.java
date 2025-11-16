package com.example.backend.admin;

import com.example.backend.stocks.service.LeaderboardService;
import com.example.backend.stocks.service.PortfolioService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin/")
public class AdminController {
    private final PortfolioService portfolioService;
    private final LeaderboardService leaderboardService;

    @Value("${admin.auth-token}")
    private String adminAuthToken;

    private void authenticate(String adminToken) {
        if (this.adminAuthToken == null || this.adminAuthToken.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Unauthorized");
        }
        if (!this.adminAuthToken.equals(adminToken)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Unauthorized");
        }
    }

    @PostMapping("portfolio/history/compute")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void signup(@RequestHeader("Admin-Token") String adminToken) {
        authenticate(adminToken);
        portfolioService.computeTodayHistory();
    }

    @PostMapping("leaderboard/compute")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void computeLeaderboard(@RequestHeader("Admin-Token") String adminToken) {
        authenticate(adminToken);
        leaderboardService.computeLeaderboardData();
    }
}
