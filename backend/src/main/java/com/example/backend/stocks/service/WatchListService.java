package com.example.backend.stocks.service;

import com.example.backend.authentication.model.User;
import com.example.backend.finance.FinanceDataSource;
import com.example.backend.finance.dto.StockInfoSimple;
import com.example.backend.stocks.dto.WatchlistRequest;
import com.example.backend.stocks.model.Watchlist;
import com.example.backend.stocks.repository.WatchListRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class WatchListService {
    private final WatchListRepository watchListRepository;
    private final FinanceDataSource financeDataSource;

    public void addWatchlist(User user, WatchlistRequest watchlistRequest) {
        Watchlist watchlist = new Watchlist();
        watchlist.setUser(user);
        watchlist.setStockSymbol(watchlistRequest.getStockSymbol());
        watchListRepository.save(watchlist);
    }

    public void deleteWatchlist(User user, WatchlistRequest watchlistRequest) {
        Optional<Watchlist> watchlist = watchListRepository.findByUserAndStockSymbol(user, watchlistRequest.getStockSymbol());
        watchlist.ifPresent(watchListRepository::delete);
    }

    public List<StockInfoSimple> getWatchlist(User user) {
        return watchListRepository.findByUser(user).stream()
                .map(w -> financeDataSource.getStockInfo(w.getStockSymbol()))
                .toList();
    }
}
