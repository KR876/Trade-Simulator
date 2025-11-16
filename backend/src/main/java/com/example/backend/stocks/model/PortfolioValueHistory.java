package com.example.backend.stocks.model;

import com.example.backend.authentication.model.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "portfolio_value_history")
@IdClass(PortfolioValueHistoryPK.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PortfolioValueHistory {

    @Id
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Id
    @Column(nullable = false)
    private LocalDate date;

    @Column(nullable = false)
    private BigDecimal value;

}
