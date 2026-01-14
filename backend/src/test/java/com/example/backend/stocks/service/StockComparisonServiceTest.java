package com.example.backend.stocks.service;

import com.example.backend.authentication.model.User;
import com.example.backend.finance.FinanceDataSource;
import com.example.backend.finance.dto.StockInfoExtended;
import com.example.backend.stocks.dto.StockComparisonResponse;
import com.example.backend.stocks.model.Portfolio;
import com.example.backend.stocks.repository.PortfolioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class StockComparisonServiceTest {

    @Mock
    private FinanceDataSource financeDataSource;

    @Mock
    private PortfolioRepository portfolioRepository;

    @InjectMocks
    private StockComparisonService stockComparisonService;

    @Test
    void compareStocks_withOwnedAndNonOwnedStocks() {
        User user = User.builder()
                .id(1L)
                .username("testuser")
                .balance(BigDecimal.valueOf(100000))
                .build();

        Portfolio nvdaPortfolio = new Portfolio(user, "yf:NVDA", 20, BigDecimal.valueOf(180.00));

        StockInfoExtended nvda = new StockInfoExtended();
        nvda.setIdentifier("yf:NVDA");
        nvda.setTicker("NVDA");
        nvda.setName("NVIDIA Corporation");
        nvda.setMarketPrice(185.0f);
        nvda.setChange(5.0f);
        nvda.setChangePercent(2.78f);
        nvda.setSector("Technology");
        nvda.setCountry("United States");

        StockInfoExtended aapl = new StockInfoExtended();
        aapl.setIdentifier("yf:AAPL");
        aapl.setTicker("AAPL");
        aapl.setName("Apple Inc.");
        aapl.setMarketPrice(178.50f);
        aapl.setChange(-1.5f);
        aapl.setChangePercent(-0.83f);
        aapl.setSector("Technology");
        aapl.setCountry("United States");

        given(financeDataSource.getStockInfoExtended("yf:NVDA")).willReturn(nvda);
        given(financeDataSource.getStockInfoExtended("yf:AAPL")).willReturn(aapl);
        given(portfolioRepository.findByUserAndStockSymbol(user, "yf:NVDA"))
                .willReturn(Optional.of(nvdaPortfolio));
        given(portfolioRepository.findByUserAndStockSymbol(user, "yf:AAPL"))
                .willReturn(Optional.empty());

        StockComparisonResponse result = stockComparisonService.compareStocks(
                List.of("yf:NVDA", "yf:AAPL"), user
        );

        assertNotNull(result);
        assertEquals(2, result.getStocks().size());

        // Verify NVDA (owned)
        var nvdaStock = result.getStocks().stream()
                .filter(s -> s.getTicker().equals("NVDA"))
                .findFirst()
                .orElseThrow();
        assertTrue(nvdaStock.isUserOwns());
        assertEquals(20, nvdaStock.getUserQuantity());
        assertEquals(BigDecimal.valueOf(180.00), nvdaStock.getUserAverageCost());
        assertNotNull(nvdaStock.getUserGainLoss());
        assertNotNull(nvdaStock.getUserGainLossPercent());

        // Verify AAPL (not owned)
        var aaplStock = result.getStocks().stream()
                .filter(s -> s.getTicker().equals("AAPL"))
                .findFirst()
                .orElseThrow();
        assertFalse(aaplStock.isUserOwns());
        assertEquals(0, aaplStock.getUserQuantity());
        assertNull(aaplStock.getUserAverageCost());
        assertNull(aaplStock.getUserGainLoss());
        assertNull(aaplStock.getUserGainLossPercent());

        // Verify interactions
        verify(financeDataSource).getStockInfoExtended("yf:NVDA");
        verify(financeDataSource).getStockInfoExtended("yf:AAPL");
        verify(portfolioRepository).findByUserAndStockSymbol(user, "yf:NVDA");
        verify(portfolioRepository).findByUserAndStockSymbol(user, "yf:AAPL");
    }

    @Test
    void compareStocks_calculatesWinnersCorrectly() {
        User user = User.builder().id(1L).username("testuser").build();

        StockInfoExtended stock1 = new StockInfoExtended();
        stock1.setIdentifier("yf:NVDA");
        stock1.setTicker("NVDA");
        stock1.setName("NVIDIA");
        stock1.setMarketPrice(185.0f);
        stock1.setChangePercent(2.78f);

        StockInfoExtended stock2 = new StockInfoExtended();
        stock2.setIdentifier("yf:INTC");
        stock2.setTicker("INTC");
        stock2.setName("Intel");
        stock2.setMarketPrice(47.50f);
        stock2.setChangePercent(1.06f);

        given(financeDataSource.getStockInfoExtended("yf:NVDA")).willReturn(stock1);
        given(financeDataSource.getStockInfoExtended("yf:INTC")).willReturn(stock2);
        given(portfolioRepository.findByUserAndStockSymbol(user, "yf:NVDA"))
                .willReturn(Optional.empty());
        given(portfolioRepository.findByUserAndStockSymbol(user, "yf:INTC"))
                .willReturn(Optional.empty());

        StockComparisonResponse result = stockComparisonService.compareStocks(
                List.of("yf:NVDA", "yf:INTC"), user
        );

        assertNotNull(result.getWinner());
        assertEquals("NVDA", result.getWinner().getBestPerformer());
        assertEquals("NVDA", result.getWinner().getHighestPrice());
        assertEquals("INTC", result.getWinner().getLowestPrice());
    }

    @Test
    void compareStocks_calculatesGainLossCorrectly() {
        User user = User.builder().id(1L).username("testuser").build();

        Portfolio portfolio = new Portfolio(user, "yf:NVDA", 20, BigDecimal.valueOf(180.00));

        StockInfoExtended nvda = new StockInfoExtended();
        nvda.setIdentifier("yf:NVDA");
        nvda.setTicker("NVDA");
        nvda.setName("NVIDIA");
        nvda.setMarketPrice(185.0f);
        nvda.setChangePercent(2.78f);

        given(financeDataSource.getStockInfoExtended("yf:NVDA")).willReturn(nvda);
        given(portfolioRepository.findByUserAndStockSymbol(user, "yf:NVDA"))
                .willReturn(Optional.of(portfolio));

        StockComparisonResponse result = stockComparisonService.compareStocks(
                List.of("yf:NVDA"), user
        );

        var stock = result.getStocks().get(0);

        assertEquals(BigDecimal.valueOf(3700.00), stock.getUserCurrentValue());

        assertEquals(BigDecimal.valueOf(100.00), stock.getUserGainLoss());

        assertTrue(stock.getUserGainLossPercent().compareTo(BigDecimal.valueOf(2.7)) > 0);
        assertTrue(stock.getUserGainLossPercent().compareTo(BigDecimal.valueOf(2.8)) < 0);
    }
}