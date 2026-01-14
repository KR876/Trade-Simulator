package com.example.backend.stocks.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AnalysisService {

    private static final int PERIODS_PER_YEAR = 252;
    private static final double RISK_FREE_RATE = 0.03;

    public Optional<Double> calculateAverageDailyGrowth(List<Double> dailyReturns) {
        if (dailyReturns.isEmpty()) {return Optional.empty();}
        double compounded = 1.0;
        for (double r : dailyReturns) {
            compounded *= (1 + r);
        }
        return Optional.of(Math.pow(compounded, 1.0 / dailyReturns.size()) - 1);
    }

    public Optional<Double> calculateVolatility(List<Double> dailyReturns) {
        double mean = mean(dailyReturns);
        int period = dailyReturns.size();

        if (period < 2) return Optional.empty();

        double variance = dailyReturns.stream()
                .mapToDouble(v -> Math.pow(v - mean, 2))
                .sum() / (period - 1);
        return Optional.of(Math.sqrt(variance));
    }

    public Optional<Double> calculateSharpeRatio(List<Double> dailyReturns) {
        double dailyRiskFreeRate = RISK_FREE_RATE / PERIODS_PER_YEAR;

        if (dailyReturns.size() < 2) return Optional.empty();

        List<Double> excessReturns = dailyReturns.stream()
                .map(r -> r - dailyRiskFreeRate)
                .collect(Collectors.toList());

        double meanExcessReturn = mean(excessReturns);

        Optional<Double> volatilityOpt = calculateVolatility(dailyReturns);

        if (volatilityOpt.isEmpty()) {
            return Optional.empty();
        }

        double volatility = volatilityOpt.get();

        if (volatility == 0.0) {
            return Optional.empty();
        }

        return Optional.of(meanExcessReturn / volatility);
    }

    public double mean(List<Double> values) {
        return values.stream()
                .mapToDouble(Double::doubleValue)
                .average()
                .orElse(0);
    }
}
