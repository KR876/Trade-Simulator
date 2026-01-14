package com.example.backend.stocks.service;

import com.example.backend.authentication.model.User;
import com.example.backend.authentication.repository.UserRepository;
import com.example.backend.finance.FinanceDataSource;
import com.example.backend.finance.dto.StockInfoExtended;
import com.example.backend.finance.dto.StockInfoSimple;
import com.example.backend.stocks.dto.Holding;
import com.example.backend.stocks.dto.PortfolioHistoryResponse;
import com.example.backend.stocks.dto.PortfolioMetricsResponse;
import com.example.backend.stocks.dto.PortfolioResponse;
import com.example.backend.stocks.mapper.PortfolioMapper;
import com.example.backend.stocks.model.Portfolio;
import com.example.backend.stocks.model.PortfolioValueHistory;
import com.example.backend.stocks.repository.PortfolioRepository;
import com.example.backend.stocks.repository.PortfolioValueHistoryRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class PortfolioService {
    private final PortfolioRepository portfolioRepository;
    private final PortfolioValueHistoryRepository portfolioValueHistoryRepository;
    private final FinanceDataSource financeDataSource;
    private final UserRepository userRepository;
    private final PortfolioMapper portfolioMapper;
    private final AnalysisService analysisService;

    public PortfolioResponse getPortfolio(User user) {
        List<Portfolio> portfolios = portfolioRepository.findByUser(user);

        List<Holding> holdings = new ArrayList<>();

        BigDecimal cash = user.getBalance();
        BigDecimal currentInvestmentValue = BigDecimal.ZERO;
        BigDecimal totalInvested = BigDecimal.ZERO;


        for (Portfolio portfolio : portfolios) {
            Holding holding = portfolioMapper.toDto(portfolio);
            String symbol = portfolio.getStockSymbol().replace("yf:", "");
            holding.setStockSymbol(symbol);

            StockInfoExtended stock = financeDataSource.getStockInfoExtended(portfolio.getStockSymbol());
            holding.setCurrentPrice(
                    (BigDecimal.valueOf(stock.getMarketPrice()))
                            .setScale(2, RoundingMode.HALF_UP));
            holding.setStockName(stock.getName());
            holding.setSector(stock.getSector());
            holding.setCountry(stock.getCountry());

            holdings.add(holding);

            currentInvestmentValue = currentInvestmentValue.add(
                    holding.getCurrentPrice().multiply(BigDecimal.valueOf(holding.getQuantity()))
            );

            totalInvested = totalInvested.add(
                    holding.getAveragePurchasePrice().multiply(BigDecimal.valueOf(holding.getQuantity()))
            );
        }

        BigDecimal currentValue = cash.add(currentInvestmentValue);
        BigDecimal portfolioReturnPercent = BigDecimal.ZERO;
        BigDecimal investmentReturnPercent = BigDecimal.ZERO;

        if (totalInvested.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal totalCapital = totalInvested.add(cash);
            portfolioReturnPercent = currentValue.subtract(totalCapital)
                    .divide(totalCapital, 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100))
                    .setScale(2, RoundingMode.HALF_UP);
            investmentReturnPercent = currentInvestmentValue.subtract(totalInvested)
                    .divide(totalInvested, 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100))
                    .setScale(2, RoundingMode.HALF_UP);
        }

        return new PortfolioResponse(
                holdings,
                cash,
                currentInvestmentValue.setScale(2, RoundingMode.HALF_UP),
                currentValue.setScale(2, RoundingMode.HALF_UP),
                totalInvested.setScale(2, RoundingMode.HALF_UP),
                investmentReturnPercent.setScale(2, RoundingMode.HALF_UP),
                portfolioReturnPercent.setScale(2, RoundingMode.HALF_UP)
        );
    }

    public PortfolioHistoryResponse getPortfolioHistory(User user) {
        LocalDate thirtyOneDaysAgo = LocalDate.now(ZoneOffset.UTC).minusDays(31);
        LocalDate yesterday = LocalDate.now(ZoneOffset.UTC).minusDays(1);
        List<PortfolioValueHistory> historyEntries =
                portfolioValueHistoryRepository.findByUserAndDateRange(user, thirtyOneDaysAgo, yesterday);

        List<LocalDate> dates = new ArrayList<>();
        List<BigDecimal> values = new ArrayList<>();
        for (PortfolioValueHistory entry : historyEntries) {
            dates.add(entry.getDate());
            values.add(entry.getValue());
        }

        return new PortfolioHistoryResponse(dates, values);
    }

    @Scheduled(cron = "0 0 23 * * *", zone = "UTC")
    @Transactional
    public void computeTodayHistory() {
        List<Portfolio> portfolios = portfolioRepository.findAll();
        List<User> users = userRepository.findAll();

        Map<String, BigDecimal> stockPriceCache = new HashMap<>();
        Map<Long, BigDecimal> userPortfolioValues = new HashMap<>();

        for (Portfolio portfolio : portfolios) {
            String symbol = portfolio.getStockSymbol();
            BigDecimal currentPrice = stockPriceCache.computeIfAbsent(symbol, k -> {
                StockInfoSimple stock = financeDataSource.getStockInfo(symbol);
                return BigDecimal.valueOf(stock.getMarketPrice())
                        .setScale(2, RoundingMode.HALF_UP);
            });

            Long userId = portfolio.getUserId();
            BigDecimal holdingValue = currentPrice.multiply(BigDecimal.valueOf(portfolio.getQuantity()));

            BigDecimal totalValue = userPortfolioValues.getOrDefault(userId, BigDecimal.ZERO);
            totalValue = totalValue.add(holdingValue);
            userPortfolioValues.put(userId, totalValue);
        }

        LocalDate todayDate = LocalDate.now(ZoneOffset.UTC);

        List<PortfolioValueHistory> historyEntries = new ArrayList<>();
        for (User user : users) {
            Long userId = user.getId();
            BigDecimal cashValue = user.getBalance();
            BigDecimal portfolioValue = userPortfolioValues.getOrDefault(userId, BigDecimal.ZERO);
            BigDecimal totalValue = cashValue.add(portfolioValue);

            historyEntries.add(new PortfolioValueHistory(user, todayDate, totalValue));
        }

        portfolioValueHistoryRepository.saveAll(historyEntries);
    }

    public PortfolioMetricsResponse calculateMetrics(User user) {
        PortfolioHistoryResponse history = getPortfolioHistory(user);

        if (history.getValues().size() < 2) {
            return new PortfolioMetricsResponse();
        }

        List<BigDecimal> values = history.getValues();
        List<Double> dailyReturns = new ArrayList<>();

        for (int i = 1; i < values.size(); i++) {
            BigDecimal previous = values.get(i - 1);
            BigDecimal current = values.get(i);

            BigDecimal dailyReturn = current
                    .subtract(previous)
                    .divide(previous, 8, RoundingMode.HALF_UP);

            dailyReturns.add(dailyReturn.doubleValue());
        }

        PortfolioMetricsResponse response = new PortfolioMetricsResponse();
        response.setAverageDailyGrowth(analysisService.calculateAverageDailyGrowth(dailyReturns).orElse(null));
        response.setVolatility(analysisService.calculateVolatility(dailyReturns).orElse(null));
        response.setSharpeRatio(analysisService.calculateSharpeRatio(dailyReturns).orElse(null));

        return response;
    }
}
