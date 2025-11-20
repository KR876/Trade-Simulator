package com.example.backend.stocks.repository;

import com.example.backend.authentication.model.User;
import com.example.backend.stocks.model.Watchlist;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WatchListRepository  extends JpaRepository<Watchlist, Long> {
    Optional<Watchlist> findByUserAndStockSymbol(User user, String stockSymbol);

    List<Watchlist> findByUser(User user);
}
