package com.example.backend.stocks.service;

import com.example.backend.authentication.model.User;
import com.example.backend.stocks.dto.TradeStatisticsResponse;
import com.example.backend.stocks.dto.TransactionHistoryResponse;
import com.example.backend.stocks.model.Transaction;
import com.example.backend.stocks.model.TransactionType;
import com.example.backend.stocks.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;

    public List<TransactionHistoryResponse> getTransactionHistory(User user) {
        return transactionRepository.findByUserOrderByTransactionDateDesc(user)
                .stream()
                .map(transaction -> new TransactionHistoryResponse(
                        transaction.getId(),
                        transaction.getStockSymbol().replace("yf:", ""),
                        transaction.getType(),
                        transaction.getQuantity(),
                        transaction.getPricePerShare(),
                        transaction.getTotalAmount(),
                        transaction.getTransactionDate()
                ))
                .collect(Collectors.toList());
    }

    public TradeStatisticsResponse getTradeStatistics(User user) {
        List<Transaction> allTransactions = transactionRepository.findByUserOrderByTransactionDateDesc(user);

        if (allTransactions.isEmpty()) {
            return TradeStatisticsResponse.builder()
                    .totalTrades(0)
                    .buyTrades(0)
                    .sellTrades(0)
                    .profitableTrades(0)
                    .unprofitableTrades(0)
                    .totalProfit(BigDecimal.ZERO)
                    .totalLoss(BigDecimal.ZERO)
                    .netProfitLoss(BigDecimal.ZERO)
                    .winRate(BigDecimal.ZERO)
                    .totalVolumeTraded(BigDecimal.ZERO)
                    .build();
        }

        int totalTrades = allTransactions.size();
        long buyTrades = allTransactions.stream()
                .filter(t -> t.getType() == TransactionType.BUY)
                .count();
        long sellTrades = allTransactions.stream()
                .filter(t -> t.getType() == TransactionType.SELL)
                .count();

        // Calculate total volume traded
        BigDecimal totalVolumeTraded = allTransactions.stream()
                .map(Transaction::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Find most traded stock
        Map<String, Long> stockCounts = allTransactions.stream()
                .collect(Collectors.groupingBy(Transaction::getStockSymbol, Collectors.counting()));

        Map.Entry<String, Long> mostTraded = stockCounts.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .orElse(null);

        String mostTradedStock = mostTraded != null ? mostTraded.getKey() : null;
        int mostTradedStockCount = mostTraded != null ? mostTraded.getValue().intValue() : 0;

        // Calculate profitable vs unprofitable trades
        Map<String, List<Transaction>> transactionsByStock = allTransactions.stream()
                .collect(Collectors.groupingBy(Transaction::getStockSymbol));

        int profitableTrades = 0;
        int unprofitableTrades = 0;
        BigDecimal totalProfit = BigDecimal.ZERO;
        BigDecimal totalLoss = BigDecimal.ZERO;

        for (Map.Entry<String, List<Transaction>> entry : transactionsByStock.entrySet()) {
            List<Transaction> stockTransactions = entry.getValue();
            stockTransactions.sort(Comparator.comparing(Transaction::getTransactionDate));

            // Calculate average purchase price from buys
            List<Transaction> buys = stockTransactions.stream()
                    .filter(t -> t.getType() == TransactionType.BUY)
                    .collect(Collectors.toList());

            List<Transaction> sells = stockTransactions.stream()
                    .filter(t -> t.getType() == TransactionType.SELL)
                    .collect(Collectors.toList());

            if (!buys.isEmpty() && !sells.isEmpty()) {
                // Calculate weighted average buy price
                BigDecimal totalBuyCost = buys.stream()
                        .map(Transaction::getTotalAmount)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                int totalBuyQuantity = buys.stream()
                        .mapToInt(Transaction::getQuantity)
                        .sum();

                BigDecimal avgBuyPrice = totalBuyCost.divide(
                        BigDecimal.valueOf(totalBuyQuantity),
                        2,
                        RoundingMode.HALF_UP
                );

                // Analyze each sell
                for (Transaction sell : sells) {
                    BigDecimal sellPrice = sell.getPricePerShare();
                    BigDecimal profitLossPerShare = sellPrice.subtract(avgBuyPrice);
                    BigDecimal profitLoss = profitLossPerShare.multiply(BigDecimal.valueOf(sell.getQuantity()));

                    if (profitLoss.compareTo(BigDecimal.ZERO) > 0) {
                        profitableTrades++;
                        totalProfit = totalProfit.add(profitLoss);
                    } else if (profitLoss.compareTo(BigDecimal.ZERO) < 0) {
                        unprofitableTrades++;
                        totalLoss = totalLoss.add(profitLoss.abs());
                    }
                }
            }
        }

        BigDecimal netProfitLoss = totalProfit.subtract(totalLoss);

        // Calculate win rate
        int totalCompletedTrades = profitableTrades + unprofitableTrades;
        BigDecimal winRate = totalCompletedTrades > 0
                ? BigDecimal.valueOf(profitableTrades)
                .divide(BigDecimal.valueOf(totalCompletedTrades), 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100))
                : BigDecimal.ZERO;

        // Calculate averages
        BigDecimal averageProfit = profitableTrades > 0
                ? totalProfit.divide(BigDecimal.valueOf(profitableTrades), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        BigDecimal averageLoss = unprofitableTrades > 0
                ? totalLoss.divide(BigDecimal.valueOf(unprofitableTrades), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        return TradeStatisticsResponse.builder()
                .totalTrades(totalTrades)
                .buyTrades((int) buyTrades)
                .sellTrades((int) sellTrades)
                .profitableTrades(profitableTrades)
                .unprofitableTrades(unprofitableTrades)
                .totalProfit(totalProfit)
                .totalLoss(totalLoss)
                .netProfitLoss(netProfitLoss)
                .winRate(winRate)
                .averageProfit(averageProfit)
                .averageLoss(averageLoss)
                .totalVolumeTraded(totalVolumeTraded)
                .mostTradedStock(mostTradedStock)
                .mostTradedStockCount(mostTradedStockCount)
                .build();
    }
}