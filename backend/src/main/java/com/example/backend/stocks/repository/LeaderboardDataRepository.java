package com.example.backend.stocks.repository;

import com.example.backend.stocks.model.LeaderboardData;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface LeaderboardDataRepository extends JpaRepository<LeaderboardData, Long> {
    @Modifying
    @Query(value = "TRUNCATE TABLE leaderboard_data", nativeQuery = true)
    void truncateTable();

    @Query("select ld from LeaderboardData ld join fetch ld.user where ld.change1d is not null order by ld.change1d desc")
    Page<LeaderboardData> findAllOrderByChange1dDesc(Pageable pageable);

    @Query("select ld from LeaderboardData ld join fetch ld.user where ld.change7d is not null order by ld.change7d desc")
    Page<LeaderboardData> findAllOrderByChange7dDesc(Pageable pageable);

    @Query("select ld from LeaderboardData ld join fetch ld.user where ld.change30d is not null order by ld.change30d desc")
    Page<LeaderboardData> findAllOrderByChange30dDesc(Pageable pageable);
}