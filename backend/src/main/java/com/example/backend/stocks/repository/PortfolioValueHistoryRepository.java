package com.example.backend.stocks.repository;

import com.example.backend.authentication.model.User;
import com.example.backend.stocks.model.PortfolioValueHistory;
import com.example.backend.stocks.model.PortfolioValueHistoryPK;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface PortfolioValueHistoryRepository extends JpaRepository<PortfolioValueHistory, PortfolioValueHistoryPK> {
    List<PortfolioValueHistory> findByDate(LocalDate date);

    @Query("select pvh from PortfolioValueHistory pvh where pvh.user = :user and pvh.date between :startDate and :endDate order by pvh.date asc")
    List<PortfolioValueHistory> findByUserAndDateRange(User user, LocalDate startDate, LocalDate endDate);
}