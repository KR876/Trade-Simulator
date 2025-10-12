package com.example.backend.stocks.repository;

import com.example.backend.authentication.model.User;
import com.example.backend.stocks.model.Portfolio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PortfolioRepository extends JpaRepository<Portfolio, Long> {
    List<Portfolio> findByUser(User user);
    Optional<Portfolio> findByUserAndStockSymbol(User user, String stockSymbol);
}