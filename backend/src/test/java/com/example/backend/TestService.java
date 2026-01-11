package com.example.backend;

import com.example.backend.authentication.model.User;
import com.example.backend.authentication.repository.UserRepository;
import com.example.backend.stocks.model.LeaderboardData;
import com.example.backend.stocks.model.PortfolioValueHistory;
import com.example.backend.stocks.repository.LeaderboardDataRepository;
import com.example.backend.stocks.repository.PortfolioValueHistoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TestService {
    private final UserRepository userRepository;
    private final LeaderboardDataRepository leaderboardDataRepository;
    private final PortfolioValueHistoryRepository portfolioValueHistoryRepository;

    @Transactional
    public void setupLeaderboardData() {
        var ld1 = new LeaderboardData();
        ld1.setUserId(1L);
        ld1.setChange1d(BigDecimal.valueOf(5.0));
        ld1.setChange7d(BigDecimal.valueOf(10.0));
        ld1.setChange30d(BigDecimal.valueOf(50.0));
        var ld2 = new LeaderboardData();
        ld2.setUserId(2L);
        ld2.setChange1d(BigDecimal.valueOf(3.0));
        ld2.setChange7d(BigDecimal.valueOf(15.0));
        ld2.setChange30d(BigDecimal.valueOf(30.0));

        leaderboardDataRepository.truncateTable();
        leaderboardDataRepository.saveAllAndFlush(List.of(ld1, ld2));
    }

    @Transactional
    public void clearPortfolioValueHistory() {
        portfolioValueHistoryRepository.deleteAll();
    }

    public List<PortfolioValueHistory> getTodayPortfolioValueHistory() {
        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        return portfolioValueHistoryRepository.findByDate(today);
    }


    @Transactional
    public void setupPortfolioValueHistory() {
        LocalDate computeDate = LocalDate.now(ZoneOffset.UTC).minusDays(1);
        LocalDate date1d = computeDate.minusDays(1);
        LocalDate date7d = computeDate.minusDays(7);
        LocalDate date30d = computeDate.minusDays(30);

        User user1 = userRepository.getReferenceById(1L);
        User user2 = userRepository.getReferenceById(2L);

        var entries = List.of(
                new PortfolioValueHistory(user1, LocalDate.of(2024, 1, 1), BigDecimal.valueOf(5.00)),
                new PortfolioValueHistory(user2, LocalDate.of(2024, 1, 1), BigDecimal.valueOf(5.00)),
                new PortfolioValueHistory(user1, computeDate, BigDecimal.valueOf(1000.00)),
                new PortfolioValueHistory(user1, date1d, BigDecimal.valueOf(950.00)),
                new PortfolioValueHistory(user1, date7d, BigDecimal.valueOf(800.00)),
                new PortfolioValueHistory(user1, date30d, BigDecimal.valueOf(500.00)),
                new PortfolioValueHistory(user2, computeDate, BigDecimal.valueOf(750.00)),
                new PortfolioValueHistory(user2, date1d, BigDecimal.valueOf(700.00)),
                new PortfolioValueHistory(user2, date7d, BigDecimal.valueOf(550.00)),
                new PortfolioValueHistory(user2, date30d, BigDecimal.valueOf(250.00))
        );

        portfolioValueHistoryRepository.deleteAll();
        portfolioValueHistoryRepository.saveAll(entries);
    }

}
