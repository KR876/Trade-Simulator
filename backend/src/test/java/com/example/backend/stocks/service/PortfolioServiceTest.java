package com.example.backend.stocks.service;

import com.example.backend.authentication.model.User;
import com.example.backend.authentication.repository.UserRepository;
import com.example.backend.finance.FinanceDataSource;
import com.example.backend.finance.dto.StockInfoExtended;
import com.example.backend.finance.dto.StockInfoSimple;
import com.example.backend.stocks.dto.Holding;
import com.example.backend.stocks.dto.PortfolioHistoryResponse;
import com.example.backend.stocks.dto.PortfolioMetricsResponse;
import com.example.backend.stocks.mapper.PortfolioMapper;
import com.example.backend.stocks.mapper.PortfolioMapperImpl;
import com.example.backend.stocks.model.Portfolio;
import com.example.backend.stocks.model.PortfolioValueHistory;
import com.example.backend.stocks.repository.PortfolioRepository;
import com.example.backend.stocks.repository.PortfolioValueHistoryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.*;

import static com.example.backend.AssertUtil.assertBigDecimalClose;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PortfolioServiceTest {
    @Spy
    private PortfolioMapper portfolioMapper = new PortfolioMapperImpl();

    @Mock
    private PortfolioRepository portfolioRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private FinanceDataSource financeDataSource;

    @Mock
    private PortfolioValueHistoryRepository portfolioValueHistoryRepository;

    @Mock
    private AnalysisService analysisService;

    @InjectMocks
    private PortfolioService portfolioService;

    @Captor
    private ArgumentCaptor<? extends Collection<PortfolioValueHistory>> pvhCaptor;

    @Test
    void getPortfolio() {
        User user = User.builder()
                .id(1L)
                .username("testuser")
                .balance(BigDecimal.valueOf(1000))
                .build();

        StockInfoExtended aaplStock = new StockInfoExtended();
        aaplStock.setIdentifier("yf:AAPL");
        aaplStock.setTicker("AAPL");
        aaplStock.setName("Apple Inc.");
        aaplStock.setMarketPrice(150.0f);
        aaplStock.setSector("Technology");
        aaplStock.setCountry("USA");

        StockInfoExtended googlStock = new StockInfoExtended();
        googlStock.setIdentifier("yf:GOOGL");
        googlStock.setTicker("GOOGL");
        googlStock.setName("Alphabet Inc.");
        googlStock.setMarketPrice(2800.0f);
        googlStock.setSector("Technology");
        googlStock.setCountry("USA");

        Portfolio pf1 = Portfolio.builder()
                .id(1L)
                .userId(1L)
                .user(user)
                .stockSymbol("yf:AAPL")
                .quantity(10)
                .averagePurchasePrice(BigDecimal.valueOf(75.00))
                .build();
        Portfolio pf2 = Portfolio.builder()
                .id(2L)
                .userId(1L)
                .user(user)
                .stockSymbol("yf:GOOGL")
                .quantity(5)
                .averagePurchasePrice(BigDecimal.valueOf(1400))
                .build();

        // given
        given(portfolioRepository.findByUser(user))
                .willReturn(List.of(pf1, pf2));
        given(financeDataSource.getStockInfoExtended("yf:AAPL"))
                .willReturn(aaplStock);
        given(financeDataSource.getStockInfoExtended("yf:GOOGL"))
                .willReturn(googlStock);

        // when
        var result = portfolioService.getPortfolio(user);

        // then
        Holding holding1 = new Holding("AAPL", "Apple Inc.", "Technology", "USA",
                10, BigDecimal.valueOf(75.00), BigDecimal.valueOf(150.00));
        Holding holding2 = new Holding("GOOGL", "Alphabet Inc.", "Technology", "USA",
                5, BigDecimal.valueOf(1400.00), BigDecimal.valueOf(2800.00));
        assertEquals(2, result.getHoldings().size());
        for (var holding : result.getHoldings()) {
            if (holding.getStockSymbol().equals("AAPL")) {
                assertEquals(holding1.getStockSymbol(), holding.getStockSymbol());
                assertEquals(holding1.getStockName(), holding.getStockName());
                assertEquals(holding1.getSector(), holding.getSector());
                assertEquals(holding1.getCountry(), holding.getCountry());
                assertEquals(holding1.getQuantity(), holding.getQuantity());
                assertBigDecimalClose(holding1.getAveragePurchasePrice(), holding.getAveragePurchasePrice());
                assertBigDecimalClose(holding1.getCurrentPrice(), holding.getCurrentPrice());
            } else if (holding.getStockSymbol().equals("GOOGL")) {
                assertEquals(holding2.getStockSymbol(), holding.getStockSymbol());
                assertEquals(holding2.getStockName(), holding.getStockName());
                assertEquals(holding2.getSector(), holding.getSector());
                assertEquals(holding2.getCountry(), holding.getCountry());
                assertEquals(holding2.getQuantity(), holding.getQuantity());
                assertBigDecimalClose(holding2.getAveragePurchasePrice(), holding.getAveragePurchasePrice());
                assertBigDecimalClose(holding2.getCurrentPrice(), holding.getCurrentPrice());
            } else {
                fail("Unexpected stock symbol in holdings: " + holding.getStockSymbol());
            }
        }

        assertBigDecimalClose(15500.00, result.getCurrentInvestmentValue());
        assertBigDecimalClose(16500.00, result.getCurrentValue());
        assertBigDecimalClose(7750.00, result.getTotalInvested());
        assertBigDecimalClose(100.00, result.getInvestmentReturnPercent());
        assertBigDecimalClose(-83.50, result.getPortfolioReturnPercent());
    }

    @Test
    void getPortfolioHistory() {
        User user = User.builder()
                .id(1L)
                .username("testuser")
                .build();

        LocalDate thirtyOneDaysAgo = LocalDate.now(ZoneOffset.UTC).minusDays(31);
        LocalDate yesterday = LocalDate.now(ZoneOffset.UTC).minusDays(1);
        List<PortfolioValueHistory> history = new ArrayList<>();
        for (int i = 0; i < 30; i++) {
            PortfolioValueHistory pvh = new PortfolioValueHistory();
            pvh.setUser(user);
            pvh.setDate(thirtyOneDaysAgo.plusDays(i));
            pvh.setValue(BigDecimal.valueOf(100 + i * 10));
            history.add(pvh);
        }

        // given
        given(portfolioValueHistoryRepository.findByUserAndDateRange(user, thirtyOneDaysAgo, yesterday))
                .willReturn(history);

        // when
        var result = portfolioService.getPortfolioHistory(user);

        // then
        assertEquals(30, result.getDates().size());
        assertEquals(30, result.getValues().size());
        for (int i = 0; i < 30; i++) {
            assertEquals(thirtyOneDaysAgo.plusDays(i), result.getDates().get(i));
            assertEquals(BigDecimal.valueOf(100 + i * 10), result.getValues().get(i));
        }
    }

    @Test
    void computeTodayHistory() {
        User user1 = User.builder()
                .id(1L)
                .username("testuser1")
                .balance(BigDecimal.valueOf(125.0))
                .build();
        User user2 = User.builder()
                .id(2L)
                .username("testuser2")
                .balance(BigDecimal.valueOf(200.0))
                .build();

        Portfolio pf1a = Portfolio.builder()
                .id(1L)
                .userId(1L)
                .user(user1)
                .stockSymbol("yf:AAPL")
                .quantity(10)
                .build();
        Portfolio pf1b = Portfolio.builder()
                .id(2L)
                .userId(1L)
                .user(user1)
                .stockSymbol("yf:GOOGL")
                .quantity(5)
                .build();

        Portfolio pf2a = Portfolio.builder()
                .id(3L)
                .userId(2L)
                .user(user2)
                .stockSymbol("yf:AAPL")
                .quantity(8)
                .build();
        Portfolio pf2b = Portfolio.builder()
                .id(4L)
                .userId(2L)
                .user(user2)
                .stockSymbol("yf:GOOGL")
                .quantity(3)
                .build();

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

        // given
        given(userRepository.findAll())
                .willReturn(List.of(user1, user2));
        given(portfolioRepository.findAll())
                .willReturn(List.of(pf1a, pf1b, pf2a, pf2b));
        given(financeDataSource.getStockInfo("yf:AAPL"))
                .willReturn(aaplStock);
        given(financeDataSource.getStockInfo("yf:GOOGL"))
                .willReturn(googlStock);

        // when
        portfolioService.computeTodayHistory();

        // then
        verify(portfolioValueHistoryRepository).saveAll(pvhCaptor.capture());
        var capturedValue = pvhCaptor.getValue();
        assertEquals(2, capturedValue.size());
        for (var pvh : capturedValue) {
            if (pvh.getUser().getId().equals(1L)) {
                assertBigDecimalClose(125 + 1500 + 14000, pvh.getValue());
            } else if (pvh.getUser().getId().equals(2L)) {
                assertBigDecimalClose(200 + 1200 + 8400, pvh.getValue());
            } else {
                fail("Unexpected user ID in portfolio value history: " + pvh.getUser().getId());
            }
        }
    }

    @Test
    void calculateMetrics_shouldPopulateMetrics_whenEnoughHistoryExists() {
        User user = User.builder()
                .id(1L)
                .username("testuser")
                .balance(BigDecimal.valueOf(1000))
                .build();

        PortfolioHistoryResponse history = mock(PortfolioHistoryResponse.class);
        List<BigDecimal> values = List.of(
                BigDecimal.valueOf(100),
                BigDecimal.valueOf(102),
                BigDecimal.valueOf(101)
        );
        when(history.getValues()).thenReturn(values);

        PortfolioService spyService = spy(portfolioService);
        doReturn(history).when(spyService).getPortfolioHistory(user);

        when(analysisService.calculateAverageDailyGrowth(anyList()))
                .thenReturn(Optional.of(0.01));
        when(analysisService.calculateVolatility(anyList()))
                .thenReturn(Optional.of(0.02));
        when(analysisService.calculateSharpeRatio(anyList()))
                .thenReturn(Optional.of(1.5));

        PortfolioMetricsResponse result = spyService.calculateMetrics(user);

        assertNotNull(result);
        assertEquals(0.01, result.getAverageDailyGrowth());
        assertEquals(0.02, result.getVolatility());
        assertEquals(1.5, result.getSharpeRatio());

        verify(analysisService).calculateAverageDailyGrowth(anyList());
        verify(analysisService).calculateVolatility(anyList());
        verify(analysisService).calculateSharpeRatio(anyList());
    }


    @Test
    void testCalculateMetricsWithLessThanTwoValues() {
        User user = new User();
        PortfolioHistoryResponse history = mock(PortfolioHistoryResponse.class);
        when(history.getValues()).thenReturn(List.of(BigDecimal.valueOf(100)));

        PortfolioService spyService = spy(portfolioService);
        doReturn(history).when(spyService).getPortfolioHistory(user);

        PortfolioMetricsResponse result = spyService.calculateMetrics(user);

        assertNotNull(result);
        assertNull(result.getAverageDailyGrowth());
        assertNull(result.getVolatility());
        assertNull(result.getSharpeRatio());
    }
}