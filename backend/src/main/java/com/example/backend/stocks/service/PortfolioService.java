package com.example.backend.stocks.service;

import com.example.backend.authentication.model.User;
import com.example.backend.authentication.repository.UserRepository;
import com.example.backend.finance.FinanceDataSource;
import com.example.backend.finance.dto.StockInfoSimple;
import com.example.backend.stocks.dto.Holding;
import com.example.backend.stocks.dto.PortfolioResponse;
import com.example.backend.stocks.mapper.PortfolioMapper;
import com.example.backend.stocks.model.Portfolio;
import com.example.backend.stocks.repository.PortfolioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PortfolioService {
    private final PortfolioRepository portfolioRepository;
    private final FinanceDataSource financeDataSource;
    private final UserRepository userRepository;
    private final PortfolioMapper portfolioMapper;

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

            StockInfoSimple stock = financeDataSource.getStockInfo(portfolio.getStockSymbol());
            holding.setCurrentPrice(
                    (BigDecimal.valueOf(stock.getMarketPrice()))
                            .setScale(2, RoundingMode.HALF_UP));
            holding.setStockName(stock.getName());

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
                portfolioReturnPercent.setScale(2, RoundingMode.HALF_UP),
                investmentReturnPercent.setScale(2, RoundingMode.HALF_UP)
        );
    }
}
