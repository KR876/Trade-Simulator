package com.example.backend.stocks.controller;

import com.example.backend.stocks.dto.LeaderboardResponse;
import com.example.backend.stocks.dto.LeaderboardType;
import com.example.backend.stocks.service.LeaderboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/public/leaderboard")
public class LeaderboardController {

    private final LeaderboardService leaderboardService;

    @GetMapping("/{type}")
    public LeaderboardResponse getLeaderboard(@PathVariable("type") String typeStr,
                                              @RequestParam(value = "page", required = false) Integer pageParam,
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
