package com.example.backend.stocks.service;

import com.example.backend.authentication.model.User;
import com.example.backend.authentication.repository.UserRepository;
import com.example.backend.finance.FinanceDataSource;
import com.example.backend.finance.dto.StockInfoSimple;
import com.example.backend.stocks.dto.TradeRequest;
import com.example.backend.stocks.mapper.TradeMapper;
import com.example.backend.stocks.mapper.TradeMapperImpl;
import com.example.backend.stocks.model.Portfolio;
import com.example.backend.stocks.model.Transaction;
import com.example.backend.stocks.model.TransactionType;
import com.example.backend.stocks.repository.PortfolioRepository;
import com.example.backend.stocks.repository.TransactionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static com.example.backend.AssertUtil.assertBigDecimalClose;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class TradeServiceTest {
    @Spy
    private TradeMapper tradeMapper = new TradeMapperImpl();

    @Mock
    private PortfolioRepository portfolioRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private FinanceDataSource financeDataSource;

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private TradeService tradeService;

    @Test
    void buyStockNew() {
        TradeRequest request = new TradeRequest("yf:AAPL", 10);

        User user = User.builder()
                .id(1L)
                .username("testuser")
                .balance(BigDecimal.valueOf(5000))
                .build();

        StockInfoSimple aaplStock = new StockInfoSimple();
        aaplStock.setIdentifier("yf:AAPL");
        aaplStock.setTicker("AAPL");
        aaplStock.setName("Apple Inc.");
        aaplStock.setMarketPrice(150.0f);

        // given
        given(financeDataSource.getStockInfo("yf:AAPL")).willReturn(aaplStock);
        given(userRepository.findByIdAndLock(1L)).willReturn(Optional.of(user));
        given(portfolioRepository.findByUserAndStockSymbol(user, "yf:AAPL")).willReturn(Optional.empty());

        // when
        var response = tradeService.buyStock(user, request);

        // then
        verify(userRepository).findByIdAndLock(1L);
        verify(financeDataSource).getStockInfo("yf:AAPL");
        verify(portfolioRepository).findByUserAndStockSymbol(user, "yf:AAPL");
        verify(userRepository).save(user);

        ArgumentCaptor<Portfolio> portfolioCaptor = ArgumentCaptor.forClass(Portfolio.class);
        verify(portfolioRepository).save(portfolioCaptor.capture());

        Portfolio savedPortfolio = portfolioCaptor.getValue();
        assertEquals(user, savedPortfolio.getUser());
        assertEquals("yf:AAPL", savedPortfolio.getStockSymbol());
        assertEquals(10, savedPortfolio.getQuantity());
        assertBigDecimalClose(150.0, savedPortfolio.getAveragePurchasePrice());

        ArgumentCaptor<Transaction> transactionCaptor = ArgumentCaptor.forClass(Transaction.class);
        verify(transactionRepository).save(transactionCaptor.capture());

        Transaction savedTransaction = transactionCaptor.getValue();
        assertEquals(user, savedTransaction.getUser());
        assertEquals("yf:AAPL", savedTransaction.getStockSymbol());
        assertEquals(TransactionType.BUY, savedTransaction.getType());
        assertEquals(10, savedTransaction.getQuantity());
        assertBigDecimalClose(150.0, savedTransaction.getPricePerShare());
        assertBigDecimalClose(1500.0, savedTransaction.getTotalAmount());

        assertBigDecimalClose(3500.0, user.getBalance());

        assertTrue(response.isSuccess());
        assertEquals("Successfully bought 10 shares of AAPL", response.getMessage());
        assertEquals("yf:AAPL", response.getStockSymbol());
        assertEquals(10, response.getQuantity());
        assertBigDecimalClose(150.0, response.getPricePerShare());
        assertBigDecimalClose(1500.0, response.getTotalAmount());
        assertBigDecimalClose(3500.0, response.getNewBalance());
    }

    @Test
    void buyStockExisting() {
        TradeRequest request = new TradeRequest("yf:AAPL", 5);

        User user = User.builder()
                .id(1L)
                .username("testuser")
                .balance(BigDecimal.valueOf(3500))
                .build();

        StockInfoSimple aaplStock = new StockInfoSimple();
        aaplStock.setIdentifier("yf:AAPL");
        aaplStock.setTicker("AAPL");
        aaplStock.setName("Apple Inc.");
        aaplStock.setMarketPrice(200.0f);

        Portfolio portfolio = new Portfolio(user, "yf:AAPL", 10, BigDecimal.valueOf(150.0));

        // given
        given(financeDataSource.getStockInfo("yf:AAPL")).willReturn(aaplStock);
        given(userRepository.findByIdAndLock(1L)).willReturn(Optional.of(user));
        given(portfolioRepository.findByUserAndStockSymbol(user, "yf:AAPL")).willReturn(Optional.of(portfolio));

        // when
        var response = tradeService.buyStock(user, request);

        // then
        verify(userRepository).findByIdAndLock(1L);
        verify(financeDataSource).getStockInfo("yf:AAPL");
        verify(portfolioRepository).findByUserAndStockSymbol(user, "yf:AAPL");
        verify(userRepository).save(user);
        verify(portfolioRepository).save(portfolio);

        assertEquals(15, portfolio.getQuantity());
        assertBigDecimalClose(166.667, portfolio.getAveragePurchasePrice());

        ArgumentCaptor<Transaction> transactionCaptor = ArgumentCaptor.forClass(Transaction.class);
        verify(transactionRepository).save(transactionCaptor.capture());

        Transaction savedTransaction = transactionCaptor.getValue();
        assertEquals(user, savedTransaction.getUser());
        assertEquals("yf:AAPL", savedTransaction.getStockSymbol());
        assertEquals(TransactionType.BUY, savedTransaction.getType());
        assertEquals(5, savedTransaction.getQuantity());
        assertBigDecimalClose(200.0, savedTransaction.getPricePerShare());
        assertBigDecimalClose(1000.0, savedTransaction.getTotalAmount());

        assertBigDecimalClose(2500.0, user.getBalance());

        assertTrue(response.isSuccess());
        assertEquals("Successfully bought 5 shares of AAPL", response.getMessage());
        assertEquals("yf:AAPL", response.getStockSymbol());
        assertEquals(5, response.getQuantity());
        assertBigDecimalClose(200.0, response.getPricePerShare());
        assertBigDecimalClose(1000.0, response.getTotalAmount());
        assertBigDecimalClose(2500.0, response.getNewBalance());
    }

    @Test
    void buyStockZeroQuantity() {
        TradeRequest request = new TradeRequest("yf:AAPL", 0);

        User user = User.builder()
                .id(1L)
                .username("testuser")
                .balance(BigDecimal.valueOf(3500))
                .build();

        // given
        given(userRepository.findByIdAndLock(1L)).willReturn(Optional.of(user));

        // when
        var response = tradeService.buyStock(user, request);

        // then
        assertFalse(response.isSuccess());
        assertEquals("Quantity must be positive", response.getMessage());
    }

    @Test
    void buyStockNegativeQuantity() {
        TradeRequest request = new TradeRequest("yf:AAPL", -1);

        User user = User.builder()
                .id(1L)
                .username("testuser")
                .balance(BigDecimal.valueOf(3500))
                .build();

        // given
        given(userRepository.findByIdAndLock(1L)).willReturn(Optional.of(user));

        // when
        var response = tradeService.buyStock(user, request);

        // then
        assertFalse(response.isSuccess());
        assertEquals("Quantity must be positive", response.getMessage());
    }

    @Test
    void buyStockNoBalance() {
        TradeRequest request = new TradeRequest("yf:AAPL", 10);

        User user = User.builder()
                .id(1L)
                .username("testuser")
                .balance(BigDecimal.valueOf(999))
                .build();

        StockInfoSimple aaplStock = new StockInfoSimple();
        aaplStock.setIdentifier("yf:AAPL");
        aaplStock.setTicker("AAPL");
        aaplStock.setName("Apple Inc.");
        aaplStock.setMarketPrice(100.0f);

        // given
        given(financeDataSource.getStockInfo("yf:AAPL")).willReturn(aaplStock);
        given(userRepository.findByIdAndLock(1L)).willReturn(Optional.of(user));

        // when
        var response = tradeService.buyStock(user, request);

        // then
        verify(userRepository).findByIdAndLock(1L);
        verify(financeDataSource).getStockInfo("yf:AAPL");

        assertFalse(response.isSuccess());
        assertEquals("Insufficient funds", response.getMessage());
    }

    @Test
    void sellStockPartial() {
        TradeRequest request = new TradeRequest("yf:AAPL", 5);

        User user = User.builder()
                .id(1L)
                .username("testuser")
                .balance(BigDecimal.valueOf(3500))
                .build();

        StockInfoSimple aaplStock = new StockInfoSimple();
        aaplStock.setIdentifier("yf:AAPL");
        aaplStock.setTicker("AAPL");
        aaplStock.setName("Apple Inc.");
        aaplStock.setMarketPrice(200.0f);

        Portfolio portfolio = new Portfolio(user, "yf:AAPL", 10, BigDecimal.valueOf(150.0));

        // given
        given(financeDataSource.getStockInfo("yf:AAPL")).willReturn(aaplStock);
        given(userRepository.findByIdAndLock(1L)).willReturn(Optional.of(user));
        given(portfolioRepository.findByUserAndStockSymbol(user, "yf:AAPL")).willReturn(Optional.of(portfolio));

        // when
        var response = tradeService.sellStock(user, request);

        // then
        verify(userRepository).findByIdAndLock(1L);
        verify(financeDataSource).getStockInfo("yf:AAPL");
        verify(portfolioRepository).findByUserAndStockSymbol(user, "yf:AAPL");
        verify(userRepository).save(user);
        verify(portfolioRepository).save(portfolio);

        assertEquals(5, portfolio.getQuantity());

        ArgumentCaptor<Transaction> transactionCaptor = ArgumentCaptor.forClass(Transaction.class);
        verify(transactionRepository).save(transactionCaptor.capture());

        Transaction savedTransaction = transactionCaptor.getValue();
        assertEquals(user, savedTransaction.getUser());
        assertEquals("yf:AAPL", savedTransaction.getStockSymbol());
        assertEquals(TransactionType.SELL, savedTransaction.getType());
        assertEquals(5, savedTransaction.getQuantity());
        assertBigDecimalClose(200.0, savedTransaction.getPricePerShare());
        assertBigDecimalClose(1000.0, savedTransaction.getTotalAmount());

        assertBigDecimalClose(4500.0, user.getBalance());

        assertTrue(response.isSuccess());
        assertEquals("Successfully sold 5 shares of AAPL", response.getMessage());
        assertEquals("yf:AAPL", response.getStockSymbol());
        assertEquals(5, response.getQuantity());
        assertBigDecimalClose(200.0, response.getPricePerShare());
        assertBigDecimalClose(1000.0, response.getTotalAmount());
        assertBigDecimalClose(4500.0, response.getNewBalance());
    }

    @Test
    void sellStockFull() {
        TradeRequest request = new TradeRequest("yf:AAPL", 10);

        User user = User.builder()
                .id(1L)
                .username("testuser")
                .balance(BigDecimal.valueOf(3500))
                .build();

        StockInfoSimple aaplStock = new StockInfoSimple();
        aaplStock.setIdentifier("yf:AAPL");
        aaplStock.setTicker("AAPL");
        aaplStock.setName("Apple Inc.");
        aaplStock.setMarketPrice(200.0f);

        Portfolio portfolio = new Portfolio(user, "yf:AAPL", 10, BigDecimal.valueOf(150.0));

        // given
        given(financeDataSource.getStockInfo("yf:AAPL")).willReturn(aaplStock);
        given(userRepository.findByIdAndLock(1L)).willReturn(Optional.of(user));
        given(portfolioRepository.findByUserAndStockSymbol(user, "yf:AAPL")).willReturn(Optional.of(portfolio));

        // when
        var response = tradeService.sellStock(user, request);

        // then
        verify(userRepository).findByIdAndLock(1L);
        verify(financeDataSource).getStockInfo("yf:AAPL");
        verify(portfolioRepository).findByUserAndStockSymbol(user, "yf:AAPL");
        verify(userRepository).save(user);
        verify(portfolioRepository).delete(portfolio);

        ArgumentCaptor<Transaction> transactionCaptor = ArgumentCaptor.forClass(Transaction.class);
        verify(transactionRepository).save(transactionCaptor.capture());

        Transaction savedTransaction = transactionCaptor.getValue();
        assertEquals(user, savedTransaction.getUser());
        assertEquals("yf:AAPL", savedTransaction.getStockSymbol());
        assertEquals(TransactionType.SELL, savedTransaction.getType());
        assertEquals(10, savedTransaction.getQuantity());
        assertBigDecimalClose(200.0, savedTransaction.getPricePerShare());
        assertBigDecimalClose(2000.0, savedTransaction.getTotalAmount());

        assertBigDecimalClose(5500.0, user.getBalance());

        assertTrue(response.isSuccess());
        assertEquals("Successfully sold 10 shares of AAPL", response.getMessage());
        assertEquals("yf:AAPL", response.getStockSymbol());
        assertEquals(10, response.getQuantity());
        assertBigDecimalClose(200.0, response.getPricePerShare());
        assertBigDecimalClose(2000.0, response.getTotalAmount());
        assertBigDecimalClose(5500.0, response.getNewBalance());
    }

    @Test
    void sellStockZeroQuantity() {
        TradeRequest request = new TradeRequest("yf:AAPL", 0);

        User user = User.builder()
                .id(1L)
                .username("testuser")
                .balance(BigDecimal.valueOf(3500))
                .build();

        // given
        given(userRepository.findByIdAndLock(1L)).willReturn(Optional.of(user));

        // when
        var response = tradeService.sellStock(user, request);

        // then
        assertFalse(response.isSuccess());
        assertEquals("Quantity must be positive", response.getMessage());
    }

    @Test
    void sellStockNegativeQuantity() {
        TradeRequest request = new TradeRequest("yf:AAPL", -1);

        User user = User.builder()
                .id(1L)
                .username("testuser")
                .balance(BigDecimal.valueOf(3500))
                .build();

        // given
        given(userRepository.findByIdAndLock(1L)).willReturn(Optional.of(user));

        // when
        var response = tradeService.sellStock(user, request);

        // then
        assertFalse(response.isSuccess());
        assertEquals("Quantity must be positive", response.getMessage());
    }

    @Test
    void sellStockNotInPortfolio() {
        TradeRequest request = new TradeRequest("yf:AAPL", 1);

        User user = User.builder()
                .id(1L)
                .username("testuser")
                .balance(BigDecimal.valueOf(3500))
                .build();

        // given
        given(userRepository.findByIdAndLock(1L)).willReturn(Optional.of(user));
        given(portfolioRepository.findByUserAndStockSymbol(user, "yf:AAPL")).willReturn(Optional.empty());

        // when
        var response = tradeService.sellStock(user, request);

        // then
        verify(userRepository).findByIdAndLock(1L);
        verify(portfolioRepository).findByUserAndStockSymbol(user, "yf:AAPL");
        assertFalse(response.isSuccess());
        assertEquals("You don't own this stock", response.getMessage());
    }

    @Test
    void sellStockInsufficientInPortfolio() {
        TradeRequest request = new TradeRequest("yf:AAPL", 5);

        User user = User.builder()
                .id(1L)
                .username("testuser")
                .balance(BigDecimal.valueOf(3500))
                .build();

        Portfolio portfolio = new Portfolio(user, "yf:AAPL", 3, BigDecimal.valueOf(150.0));

        // given
        given(userRepository.findByIdAndLock(1L)).willReturn(Optional.of(user));
        given(portfolioRepository.findByUserAndStockSymbol(user, "yf:AAPL")).willReturn(Optional.of(portfolio));

        // when
        var response = tradeService.sellStock(user, request);

        // then
        verify(userRepository).findByIdAndLock(1L);
        verify(portfolioRepository).findByUserAndStockSymbol(user, "yf:AAPL");
        assertFalse(response.isSuccess());
        assertEquals("Insufficient stock quantity. You own 3 shares", response.getMessage());
    }
}