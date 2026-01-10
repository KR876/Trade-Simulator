package com.example.backend.stocks.service;

import com.example.backend.authentication.model.User;
import com.example.backend.finance.FinanceDataSource;
import com.example.backend.finance.dto.StockInfoSimple;
import com.example.backend.stocks.dto.WatchlistRequest;
import com.example.backend.stocks.model.Watchlist;
import com.example.backend.stocks.repository.WatchListRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.verify;

@ExtendWith(MockitoExtension.class)
class WatchListServiceTest {
    @Mock
    private FinanceDataSource financeDataSource;

    @Mock
    private WatchListRepository watchListRepository;

    @InjectMocks
    private WatchListService watchListService;

    @Test
    void addWatchlist() {
        // given
        User user = User.builder()
                .id(1L)
                .username("testuser")
                .balance(BigDecimal.valueOf(1000.0))
                .build();
        WatchlistRequest request = new WatchlistRequest();
        request.setStockSymbol("AAPL");

        // when
        watchListService.addWatchlist(user, request);

        // then
        ArgumentCaptor<Watchlist> watchlistCaptor = ArgumentCaptor.forClass(Watchlist.class);
        verify(watchListRepository).save(watchlistCaptor.capture());

        Watchlist savedWatchlist = watchlistCaptor.getValue();
        assertEquals(user, savedWatchlist.getUser());
        assertEquals("AAPL", savedWatchlist.getStockSymbol());
    }

    @Test
    void deleteWatchlist() {
        // given
        User user = User.builder()
                .id(1L)
                .username("testuser")
                .balance(BigDecimal.valueOf(1000.0))
                .build();
        Watchlist watchlist = new Watchlist();
        watchlist.setStockSymbol("AAPL");
        watchlist.setUser(user);

        given(watchListRepository.findByUserAndStockSymbol(user, "AAPL"))
                .willReturn(java.util.Optional.of(watchlist));

        // when
        WatchlistRequest deleteRequest = new WatchlistRequest();
        deleteRequest.setStockSymbol("AAPL");
        watchListService.deleteWatchlist(user, deleteRequest);

        // then
        verify(watchListRepository).delete(watchlist);
    }

    @Test
    void getWatchlist() {
        // given
        User user = User.builder()
                .id(1L)
                .username("testuser")
                .balance(BigDecimal.valueOf(1000.0))
                .build();

        Watchlist watchlist1 = new Watchlist();
        watchlist1.setStockSymbol("AAPL");
        watchlist1.setUser(user);

        Watchlist watchlist2 = new Watchlist();
        watchlist2.setStockSymbol("GOOGL");
        watchlist2.setUser(user);

        StockInfoSimple aaplStock = new StockInfoSimple();
        aaplStock.setIdentifier("AAPL");
        aaplStock.setTicker("AAPL");
        aaplStock.setName("Apple Inc.");
        aaplStock.setMarketPrice(150.0f);
        StockInfoSimple googlStock = new StockInfoSimple();
        googlStock.setIdentifier("GOOGL");
        googlStock.setTicker("GOOGL");
        googlStock.setName("Alphabet Inc.");
        googlStock.setMarketPrice(2800.0f);

        given(watchListRepository.findByUser(user))
                .willReturn(java.util.List.of(watchlist1, watchlist2));
        given(financeDataSource.getStockInfo("AAPL"))
                .willReturn(aaplStock);
        given(financeDataSource.getStockInfo("GOOGL"))
                .willReturn(googlStock);

        // when
        List<StockInfoSimple> watchlist = watchListService.getWatchlist(user);

        // then
        verify(financeDataSource).getStockInfo("AAPL");
        verify(financeDataSource).getStockInfo("GOOGL");
        assertEquals(2, watchlist.size());
        assertTrue(watchlist.contains(aaplStock));
        assertTrue(watchlist.contains(googlStock));
    }
}