package com.example.backend.stocks.service;

import com.example.backend.authentication.model.User;
import com.example.backend.authentication.repository.UserRepository;
import com.example.backend.stocks.dto.LeaderboardEntry;
import com.example.backend.stocks.dto.LeaderboardType;
import com.example.backend.stocks.model.LeaderboardData;
import com.example.backend.stocks.model.PortfolioValueHistory;
import com.example.backend.stocks.repository.LeaderboardDataRepository;
import com.example.backend.stocks.repository.PortfolioValueHistoryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Collection;
import java.util.List;

import static com.example.backend.AssertUtil.assertBigDecimalClose;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

@ExtendWith(MockitoExtension.class)
class LeaderboardServiceTest {
    @Mock
    private UserRepository userRepository;

    @Mock
    private PortfolioValueHistoryRepository portfolioValueHistoryRepository;

    @Mock
    private LeaderboardDataRepository leaderboardDataRepository;

    @InjectMocks
    private LeaderboardService leaderboardService;

    @Captor
    private ArgumentCaptor<? extends Collection<LeaderboardData>> leaderboardDataCaptor;

    @Test
    void getLeaderboard1d() {
        User user1 = User.builder()
                .id(1L)
                .username("testuser1")
                .build();
        User user2 = User.builder()
                .id(2L)
                .username("testuser2")
                .build();
        LeaderboardData ld1 = new LeaderboardData(user1.getId(), user1, BigDecimal.valueOf(5.0), BigDecimal.valueOf(10.0), BigDecimal.valueOf(15.0));
        LeaderboardData ld2 = new LeaderboardData(user2.getId(), user2, BigDecimal.valueOf(3.0), BigDecimal.valueOf(6.0), BigDecimal.valueOf(9.0));

        // given
        given(leaderboardDataRepository.findAllOrderByChange1dDesc(Pageable.ofSize(10).withPage(0)))
                .willReturn(new PageImpl<>(List.of(ld1, ld2)));

        // when
        var response = leaderboardService.getLeaderboard(LeaderboardType.CHANGE_1D, 10, 1);

        // then
        List<LeaderboardEntry> expected = List.of(
                new LeaderboardEntry(1, "testuser1", 5.0),
                new LeaderboardEntry(2, "testuser2", 3.0)
        );

        assertNotNull(response);
        assertEquals(expected, response.getEntries());
        assertEquals(1, response.getTotalPages());
        assertEquals(2, response.getTotalEntries());
    }

    @Test
    void getLeaderboard7d() {
        User user1 = User.builder()
                .id(1L)
                .username("testuser1")
                .build();
        User user2 = User.builder()
                .id(2L)
                .username("testuser2")
                .build();
        LeaderboardData ld1 = new LeaderboardData(user1.getId(), user1, BigDecimal.valueOf(5.0), BigDecimal.valueOf(10.0), BigDecimal.valueOf(15.0));
        LeaderboardData ld2 = new LeaderboardData(user2.getId(), user2, BigDecimal.valueOf(3.0), BigDecimal.valueOf(6.0), BigDecimal.valueOf(9.0));

        // given
        given(leaderboardDataRepository.findAllOrderByChange7dDesc(Pageable.ofSize(10).withPage(0)))
                .willReturn(new PageImpl<>(List.of(ld1, ld2)));

        // when
        var response = leaderboardService.getLeaderboard(LeaderboardType.CHANGE_7D, 10, 1);

        // then
        List<LeaderboardEntry> expected = List.of(
                new LeaderboardEntry(1, "testuser1", 10.0),
                new LeaderboardEntry(2, "testuser2", 6.0)
        );

        assertNotNull(response);
        assertEquals(expected, response.getEntries());
        assertEquals(1, response.getTotalPages());
        assertEquals(2, response.getTotalEntries());
    }

    @Test
    void getLeaderboard30d() {
        User user1 = User.builder()
                .id(1L)
                .username("testuser1")
                .build();
        User user2 = User.builder()
                .id(2L)
                .username("testuser2")
                .build();
        LeaderboardData ld1 = new LeaderboardData(user1.getId(), user1, BigDecimal.valueOf(5.0), BigDecimal.valueOf(10.0), BigDecimal.valueOf(15.0));
        LeaderboardData ld2 = new LeaderboardData(user2.getId(), user2, BigDecimal.valueOf(3.0), BigDecimal.valueOf(6.0), BigDecimal.valueOf(9.0));

        // given
        given(leaderboardDataRepository.findAllOrderByChange30dDesc(Pageable.ofSize(10).withPage(0)))
                .willReturn(new PageImpl<>(List.of(ld1, ld2)));

        // when
        var response = leaderboardService.getLeaderboard(LeaderboardType.CHANGE_30D, 10, 1);

        // then
        List<LeaderboardEntry> expected = List.of(
                new LeaderboardEntry(1, "testuser1", 15.0),
                new LeaderboardEntry(2, "testuser2", 9.0)
        );

        assertNotNull(response);
        assertEquals(expected, response.getEntries());
        assertEquals(1, response.getTotalPages());
        assertEquals(2, response.getTotalEntries());
    }

    @Test
    void computeLeaderboardData() {
        LocalDate computeDate = LocalDate.now(ZoneOffset.UTC).minusDays(1);
        LocalDate date1d = computeDate.minusDays(1);
        LocalDate date7d = computeDate.minusDays(7);
        LocalDate date30d = computeDate.minusDays(30);
        User user1 = User.builder()
                .id(1L)
                .username("testuser1")
                .build();
        User user2 = User.builder()
                .id(2L)
                .username("testuser2")
                .build();

        // given
        given(userRepository.findAll()).willReturn(List.of(user1, user2));

        var nowPvh1 = new PortfolioValueHistory(user1, computeDate, BigDecimal.valueOf(1000));
        var nowPvh2 = new PortfolioValueHistory(user2, computeDate, BigDecimal.valueOf(750));
        given(portfolioValueHistoryRepository.findByDate(computeDate))
                .willReturn(List.of(nowPvh1, nowPvh2));

        var pvh1d1 = new PortfolioValueHistory(user1, computeDate, BigDecimal.valueOf(950));
        var pvh1d2 = new PortfolioValueHistory(user2, computeDate, BigDecimal.valueOf(700));
        given(portfolioValueHistoryRepository.findByDate(date1d))
                .willReturn(List.of(pvh1d1, pvh1d2));

        var pvh7d1 = new PortfolioValueHistory(user1, computeDate, BigDecimal.valueOf(800));
        var pvh7d2 = new PortfolioValueHistory(user2, computeDate, BigDecimal.valueOf(550));
        given(portfolioValueHistoryRepository.findByDate(date7d))
                .willReturn(List.of(pvh7d1, pvh7d2));

        var pvh30d1 = new PortfolioValueHistory(user1, computeDate, BigDecimal.valueOf(500));
        var pvh30d2 = new PortfolioValueHistory(user2, computeDate, BigDecimal.valueOf(250));
        given(portfolioValueHistoryRepository.findByDate(date30d))
                .willReturn(List.of(pvh30d1, pvh30d2));

        // when
        leaderboardService.computeLeaderboardData();

        // then
        then(leaderboardDataRepository).should().truncateTable();
        then(leaderboardDataRepository).should().saveAll(leaderboardDataCaptor.capture());

        var savedLeaderboardData = leaderboardDataCaptor.getValue();
        assertEquals(2, savedLeaderboardData.size());
        for (var data : savedLeaderboardData) {
            if (data.getUserId().equals(1L)) {
                assertBigDecimalClose(5.26, data.getChange1d());
                assertBigDecimalClose(25.00, data.getChange7d());
                assertBigDecimalClose(100.00, data.getChange30d());
            } else if (data.getUserId().equals(2L)) {
                assertBigDecimalClose(7.14, data.getChange1d());
                assertBigDecimalClose(36.36, data.getChange7d());
                assertBigDecimalClose(200.00, data.getChange30d());
            } else {
                fail("Unexpected user ID in leaderboard data: " + data.getUserId());
            }
        }
    }

}