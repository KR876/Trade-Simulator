package com.example.backend.stocks.repository;

import com.example.backend.stocks.model.LeaderboardData;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface LeaderboardDataRepository extends JpaRepository<LeaderboardData, Long> {
    @Modifying
    @Query(value = "TRUNCATE TABLE leaderboard_data", nativeQuery = true)
    void truncateTable();
}