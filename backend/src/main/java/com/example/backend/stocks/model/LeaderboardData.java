package com.example.backend.stocks.model;

import com.example.backend.authentication.model.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "leaderboard_data")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LeaderboardData {

    @Id
    @Column(nullable = false)
    private Long userId;

    @OneToOne(fetch = FetchType.LAZY)
    @PrimaryKeyJoinColumn(name = "user_id")
    private User user;

    @Column(name = "change_1d")
    private BigDecimal change1d;

    @Column(name = "change_7d")
    private BigDecimal change7d;

    @Column(name = "change_30d")
    private BigDecimal change30d;
}
