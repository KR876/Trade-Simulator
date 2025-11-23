package com.example.backend.stocks.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LeaderboardResponse {
    private int totalPages;
    private long totalEntries;
    private List<LeaderboardEntry> entries;
}
