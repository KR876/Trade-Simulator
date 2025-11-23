package com.example.backend.stocks.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class LeaderboardEntry {
    private Integer rank;
    private String username;
    private Double changePercent;
}
