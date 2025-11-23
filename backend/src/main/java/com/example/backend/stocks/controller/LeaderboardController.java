package com.example.backend.stocks.controller;

import com.example.backend.stocks.dto.LeaderboardResponse;
import com.example.backend.stocks.dto.LeaderboardType;
import com.example.backend.stocks.service.LeaderboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/public/leaderboard")
@Tag(name = "Leaderboard", description = "Operations related to leaderboards")
public class LeaderboardController {

    private final LeaderboardService leaderboardService;

    @Operation(
            summary = "Get leaderboard by type",
            description = "Retrieves the leaderboard based on the specified type."
    )
    @ApiResponse(responseCode = "200", description = "Leaderboard retrieved successfully")
    @GetMapping("/{type}")
    public LeaderboardResponse getLeaderboard(
            @Parameter(description = "The type of leaderboard to retrieve (change-1d, change-7d, change-30d)")
            @PathVariable("type") String typeStr,
            @Parameter(description = "Page number for pagination (default is 1)")
            @RequestParam(value = "page", required = false) Integer pageParam,
            @Parameter(description = "Number of entries per page (default is 100)")
            @RequestParam(value = "limit", required = false) Integer limitParam) {
        LeaderboardType type = switch (typeStr.toLowerCase()) {
            case "change-1d" -> LeaderboardType.CHANGE_1D;
            case "change-7d" -> LeaderboardType.CHANGE_7D;
            case "change-30d" -> LeaderboardType.CHANGE_30D;
            default ->
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown leaderboard type: " + typeStr);
        };

        int page = (pageParam != null) ? pageParam : 1;
        int limit = (limitParam != null) ? limitParam : 100;

        try {
            return leaderboardService.getLeaderboard(type, limit, page);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }
}
