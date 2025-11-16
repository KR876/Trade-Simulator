package com.example.backend.stocks.service;

import com.example.backend.authentication.model.User;
import com.example.backend.authentication.repository.UserRepository;
import com.example.backend.stocks.model.LeaderboardData;
import com.example.backend.stocks.model.PortfolioValueHistory;
import com.example.backend.stocks.repository.LeaderboardDataRepository;
import com.example.backend.stocks.repository.PortfolioValueHistoryRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class LeaderboardService {
    private final UserRepository userRepository;
    private final PortfolioValueHistoryRepository portfolioValueHistoryRepository;
    private final LeaderboardDataRepository leaderboardDataRepository;

    @Transactional
    @Scheduled(cron = "0 30 0 * * ?", zone = "UTC")
    public void computeLeaderboardData() {
        LocalDate computeDate = LocalDate.now(ZoneOffset.UTC).minusDays(1);
        LocalDate date1d = computeDate.minusDays(1);
        LocalDate date7d = computeDate.minusDays(7);
        LocalDate date30d = computeDate.minusDays(30);

        List<User> allUsers = userRepository.findAll();
        Map<User, LeaderboardData> userLeaderboards = new HashMap<>();
        for (User user : allUsers) {
            LeaderboardData leaderboardData = new LeaderboardData();
            leaderboardData.setUserId(user.getId());
            userLeaderboards.put(user, leaderboardData);
        }

        Map<User, BigDecimal> currentPortfolioValues = new HashMap<>();
        for (PortfolioValueHistory historyRow : portfolioValueHistoryRepository.findByDate(computeDate)) {
            currentPortfolioValues.put(historyRow.getUser(), historyRow.getValue());
        }

        for (PortfolioValueHistory historyRow : portfolioValueHistoryRepository.findByDate(date1d)) {
            LeaderboardData leaderboardData = userLeaderboards.get(historyRow.getUser());
            BigDecimal currentValue = currentPortfolioValues.get(historyRow.getUser());
            if (leaderboardData != null && currentValue != null) {
                BigDecimal previousValue = historyRow.getValue();
                BigDecimal change = currentValue.subtract(previousValue)
                        .divide(previousValue, 4, RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(100));
                leaderboardData.setChange1d(change);
            }
        }

        for (PortfolioValueHistory historyRow : portfolioValueHistoryRepository.findByDate(date7d)) {
            LeaderboardData leaderboardData = userLeaderboards.get(historyRow.getUser());
            BigDecimal currentValue = currentPortfolioValues.get(historyRow.getUser());
            if (leaderboardData != null && currentValue != null) {
                BigDecimal previousValue = historyRow.getValue();
                BigDecimal change = currentValue.subtract(previousValue)
                        .divide(previousValue, 4, RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(100));
                leaderboardData.setChange7d(change);
            }
        }

        for (PortfolioValueHistory historyRow : portfolioValueHistoryRepository.findByDate(date30d)) {
            LeaderboardData leaderboardData = userLeaderboards.get(historyRow.getUser());
            BigDecimal currentValue = currentPortfolioValues.get(historyRow.getUser());
            if (leaderboardData != null && currentValue != null) {
                BigDecimal previousValue = historyRow.getValue();
                BigDecimal change = currentValue.subtract(previousValue)
                        .divide(previousValue, 4, RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(100));
                leaderboardData.setChange30d(change);
            }
        }

        leaderboardDataRepository.truncateTable();
        leaderboardDataRepository.saveAll(userLeaderboards.values());
    }
}
