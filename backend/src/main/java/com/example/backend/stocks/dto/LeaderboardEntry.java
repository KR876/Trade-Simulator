package com.example.backend.stocks.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
@Schema(description = "An entry in the leaderboard representing a user's performance")
public class LeaderboardEntry {
    @Schema(
            description = "Rank of the leaderboard entry (starting from 1)",
            example = "1"
    )
    private Integer rank;

    @Schema(
            description = "Username of the leaderboard entry",
            example = "trader_john"
    )
    private String username;

    @Schema(
            description = "Percentage change in the user's portfolio value",
            example = "12.5"
    )
    private Double changePercent;
}
