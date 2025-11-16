package com.example.backend.stocks.repository;

import com.example.backend.stocks.model.PortfolioValueHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface PortfolioValueHistoryRepository extends JpaRepository<PortfolioValueHistory, Long> {
    List<PortfolioValueHistory> findByDate(LocalDate date);
}