package com.example.backend.stocks.service;

import com.example.backend.authentication.model.User;
import com.example.backend.stocks.dto.TradeStatisticsResponse;
import com.example.backend.stocks.dto.TransactionHistoryResponse;
import com.example.backend.stocks.model.Transaction;
import com.example.backend.stocks.model.TransactionType;
import com.example.backend.stocks.repository.TransactionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static com.example.backend.AssertUtil.assertBigDecimalClose;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.BDDMockito.given;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {
    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private TransactionService transactionService;

    @Test
    void getTransactionHistory() {
        User user = User.builder()
                .id(1L)
                .username("testuser")
                .balance(BigDecimal.valueOf(5000))
                .build();

        Transaction tx1 = new Transaction(user, "yf:AAPL", TransactionType.BUY, 10,
                BigDecimal.valueOf(150), BigDecimal.valueOf(1500));
        tx1.setId(1L);
        tx1.setTransactionDate(LocalDateTime.of(2024, 1, 10, 10, 0));

        Transaction tx2 = new Transaction(user, "yf:AAPL", TransactionType.SELL, 10,
                BigDecimal.valueOf(200), BigDecimal.valueOf(2000));
        tx2.setId(2L);
        tx2.setTransactionDate(LocalDateTime.of(2024, 1, 11, 10, 0));

        // given
        given(transactionRepository.findByUserOrderByTransactionDateDesc(user))
                .willReturn(List.of(tx2, tx1));

        // when
        var history = transactionService.getTransactionHistory(user);

        // then
        assertNotNull(history);
        assertEquals(2, history.size());

        var expectedFirst = new TransactionHistoryResponse(2L, "AAPL", TransactionType.SELL, 10,
                BigDecimal.valueOf(200), BigDecimal.valueOf(2000),
                LocalDateTime.of(2024, 1, 11, 10, 0));
        var expectedSecond = new TransactionHistoryResponse(1L, "AAPL", TransactionType.BUY, 10,
                BigDecimal.valueOf(150), BigDecimal.valueOf(1500),
                LocalDateTime.of(2024, 1, 10, 10, 0));
        assertEquals(expectedFirst, history.get(0));
        assertEquals(expectedSecond, history.get(1));
    }

    @Test
    void getTradeStatistics_withNoTransactions_returnsEmptyStats() {
        User user = User.builder().id(1L).username("testuser").build();

        given(transactionRepository.findByUserOrderByTransactionDateDesc(user))
                .willReturn(new ArrayList<>());

        TradeStatisticsResponse result = transactionService.getTradeStatistics(user);

        // Verify all stats are zero
        assertEquals(0, result.getTotalTrades());
        assertEquals(0, result.getBuyTrades());
        assertEquals(0, result.getSellTrades());
        assertBigDecimalClose(0, result.getNetProfitLoss());
    }

    @Test
    void getTradeStatistics_withOnlyBuys_countsCorrectly() {
        User user = User.builder().id(1L).username("testuser").build();

        List<Transaction> transactions = List.of(
                createTransaction(user, "yf:NVDA", TransactionType.BUY, 10, 180.0),
                createTransaction(user, "yf:INTC", TransactionType.BUY, 5, 45.0)
        );

        given(transactionRepository.findByUserOrderByTransactionDateDesc(user))
                .willReturn(transactions);

        TradeStatisticsResponse result = transactionService.getTradeStatistics(user);

        assertEquals(2, result.getTotalTrades());
        assertEquals(2, result.getBuyTrades());
        assertEquals(0, result.getSellTrades());
    }

    @Test
    void getTradeStatistics_withProfitableTrade_calculatesCorrectly() {
        User user = User.builder().id(1L).username("testuser").build();

        List<Transaction> transactions = List.of(
                createTransaction(user, "yf:AAPL", TransactionType.BUY, 10, 100.0),
                createTransaction(user, "yf:AAPL", TransactionType.SELL, 5, 120.0)
        );

        given(transactionRepository.findByUserOrderByTransactionDateDesc(user))
                .willReturn(transactions);

        TradeStatisticsResponse result = transactionService.getTradeStatistics(user);

        assertEquals(1, result.getProfitableTrades());
        assertEquals(0, result.getUnprofitableTrades());
        assertBigDecimalClose(100.0, result.getTotalProfit());
        assertBigDecimalClose(100.0, result.getWinRate());
    }

    @Test
    void getTradeStatistics_findsMostTradedStock() {
        User user = User.builder().id(1L).username("testuser").build();

        List<Transaction> transactions = List.of(
                createTransaction(user, "yf:NVDA", TransactionType.BUY, 10, 180.0),
                createTransaction(user, "yf:NVDA", TransactionType.SELL, 5, 185.0),
                createTransaction(user, "yf:NVDA", TransactionType.BUY, 5, 190.0),
                createTransaction(user, "yf:INTC", TransactionType.BUY, 10, 45.0)
        );

        given(transactionRepository.findByUserOrderByTransactionDateDesc(user))
                .willReturn(transactions);

        TradeStatisticsResponse result = transactionService.getTradeStatistics(user);

        assertEquals("yf:NVDA", result.getMostTradedStock());
        assertEquals(3, result.getMostTradedStockCount());
    }

    private Transaction createTransaction(User user, String symbol, TransactionType type,
                                          int quantity, double price) {
        Transaction transaction = new Transaction(user, symbol, type, quantity,
                BigDecimal.valueOf(price), BigDecimal.valueOf(price * quantity));
        transaction.setTransactionDate(LocalDateTime.now());
        return transaction;
    }
}