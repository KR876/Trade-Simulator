package com.example.backend.stocks.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Response containing a list of leaderboard entries")
public class LeaderboardResponse {
    @Schema(
            description = "Total number of pages in the leaderboard",
            example = "5"
    )
    private int totalPages;

    @Schema(
            description = "Total number of leaderboard entries",
            example = "50"
    )
    private long totalEntries;

    @Schema(
            description = "List of leaderboard entries for the current page"
    )
    private List<LeaderboardEntry> entries;
}
