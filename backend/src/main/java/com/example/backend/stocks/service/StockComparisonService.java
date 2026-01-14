package com.example.backend.stocks.service;

import com.example.backend.authentication.model.User;
import com.example.backend.finance.FinanceDataSource;
import com.example.backend.finance.dto.StockInfoExtended;
import com.example.backend.stocks.dto.ComparedStock;
import com.example.backend.stocks.dto.StockComparisonResponse;
import com.example.backend.stocks.model.Portfolio;
import com.example.backend.stocks.repository.PortfolioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class StockComparisonService {

    private final FinanceDataSource financeDataSource;
    private final PortfolioRepository portfolioRepository;

    public StockComparisonResponse compareStocks(List<String> identifiers, User user) {
        List<ComparedStock> comparedStocks = identifiers.stream()
                .map(identifier -> buildComparedStock(identifier, user))
                .toList();

        StockComparisonResponse.ComparisonWinner winner = calculateWinner(comparedStocks);

        return StockComparisonResponse.builder()
                .stocks(comparedStocks)
                .winner(winner)
                .build();
    }

    private ComparedStock buildComparedStock(String identifier, User user) {
        StockInfoExtended stockInfo = financeDataSource.getStockInfoExtended(identifier);

        Optional<Portfolio> portfolioOpt = portfolioRepository.findByUserAndStockSymbol(user, identifier);

        ComparedStock.ComparedStockBuilder builder = ComparedStock.builder()
                .identifier(identifier)
                .ticker(stockInfo.getTicker())
                .name(stockInfo.getName())
                .currentPrice(stockInfo.getMarketPrice())
                .changePercent(stockInfo.getChangePercent())
                .change(stockInfo.getChange())
                .sector(stockInfo.getSector())
                .country(stockInfo.getCountry())
                .userOwns(portfolioOpt.isPresent());

        if (portfolioOpt.isPresent()) {
            Portfolio portfolio = portfolioOpt.get();
            BigDecimal currentPrice = BigDecimal.valueOf(stockInfo.getMarketPrice());
            BigDecimal currentValue = currentPrice.multiply(BigDecimal.valueOf(portfolio.getQuantity()));
            BigDecimal costBasis = portfolio.getAveragePurchasePrice().multiply(BigDecimal.valueOf(portfolio.getQuantity()));
            BigDecimal gainLoss = currentValue.subtract(costBasis);
            BigDecimal gainLossPercent = costBasis.compareTo(BigDecimal.ZERO) != 0
                    ? gainLoss.divide(costBasis, 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100))
                    : BigDecimal.ZERO;

            builder
                    .userQuantity(portfolio.getQuantity())
                    .userAverageCost(portfolio.getAveragePurchasePrice())
                    .userCurrentValue(currentValue)
                    .userGainLoss(gainLoss)
                    .userGainLossPercent(gainLossPercent);
        } else {
            builder
                    .userQuantity(0)
                    .userAverageCost(null)
                    .userCurrentValue(null)
                    .userGainLoss(null)
                    .userGainLossPercent(null);
        }

        return builder.build();
    }

    private StockComparisonResponse.ComparisonWinner calculateWinner(List<ComparedStock> stocks) {
        String bestPerformer = stocks.stream()
                .max(Comparator.comparing(ComparedStock::getChangePercent))
                .map(ComparedStock::getTicker)
                .orElse(null);

        String highestPrice = stocks.stream()
                .max(Comparator.comparing(ComparedStock::getCurrentPrice))
                .map(ComparedStock::getTicker)
                .orElse(null);

        String lowestPrice = stocks.stream()
                .min(Comparator.comparing(ComparedStock::getCurrentPrice))
                .map(ComparedStock::getTicker)
                .orElse(null);

        String userBestInvestment = stocks.stream()
                .filter(ComparedStock::isUserOwns)
                .filter(s -> s.getUserGainLossPercent() != null)
                .max(Comparator.comparing(ComparedStock::getUserGainLossPercent))
                .map(ComparedStock::getTicker)
                .orElse(null);

        return StockComparisonResponse.ComparisonWinner.builder()
                .bestPerformer(bestPerformer)
                .highestPrice(highestPrice)
                .lowestPrice(lowestPrice)
                .userBestInvestment(userBestInvestment)
                .build();
    }
}