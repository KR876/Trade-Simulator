package com.example.backend.admin;

import com.example.backend.stocks.service.LeaderboardService;
import com.example.backend.stocks.service.PortfolioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin/")
@Tag(name = "Admin", description = "Administrative operations")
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

    @Operation(
            summary = "Compute today's portfolio history for all users",
            description = "Triggers the computation of today's portfolio history for all users. "
    )
    @ApiResponse(responseCode = "204", description = "Portfolio history computation completed successfully")
    @PostMapping("portfolio/history/compute")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void computeHistory(
            @Parameter(description = "Admin authentication token", required = true)
            @RequestHeader("Admin-Token") String adminToken
    ) {
        authenticate(adminToken);
        portfolioService.computeTodayHistory();
    }

    @Operation(
            summary = "Compute leaderboard data",
            description = "Triggers the computation of the leaderboard data based on user portfolio histories."
    )
    @ApiResponse(responseCode = "204", description = "Leaderboard computation completed successfully")
    @PostMapping("leaderboard/compute")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void computeLeaderboard(
            @Parameter(description = "Admin authentication token", required = true)
            @RequestHeader("Admin-Token") String adminToken
    ) {
        authenticate(adminToken);
        leaderboardService.computeLeaderboardData();
    }
}
