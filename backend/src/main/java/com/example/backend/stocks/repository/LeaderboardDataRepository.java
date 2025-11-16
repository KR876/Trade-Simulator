package com.example.backend.stocks.repository;

import com.example.backend.stocks.model.LeaderboardData;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LeaderboardDataRepository extends JpaRepository<LeaderboardData, Long> {
    @Modifying
    @Query(value = "TRUNCATE TABLE leaderboard_data", nativeQuery = true)
    void truncateTable();

    @Query("select ld from LeaderboardData ld join fetch ld.user where ld.change1d is not null order by ld.change1d desc")
    List<LeaderboardData> findAllOrderByChange1dDesc();

    @Query("select ld from LeaderboardData ld join fetch ld.user where ld.change7d is not null order by ld.change7d desc")
    List<LeaderboardData> findAllOrderByChange7dDesc();

    @Query("select ld from LeaderboardData ld join fetch ld.user where ld.change30d is not null order by ld.change30d desc")
    List<LeaderboardData> findAllOrderByChange30dDesc();
}