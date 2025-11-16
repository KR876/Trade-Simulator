package com.example.backend.stocks.repository;

import com.example.backend.stocks.model.PortfolioValueHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PortfolioValueHistoryRepository extends JpaRepository<PortfolioValueHistory, Long> {
}