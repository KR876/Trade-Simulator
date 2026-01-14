package com.example.backend.stocks.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class AnalysisServiceTest {
    private AnalysisService analysisService;

    @BeforeEach
    void setUp() {
        analysisService = new AnalysisService();
    }

    @Test
    void calculateAverageDailyGrowth_shouldReturnCorrectValue() {
        List<Double> dailyReturns = List.of(0.01, 0.02, -0.01);

        Optional<Double> result =
                analysisService.calculateAverageDailyGrowth(dailyReturns);

        double expected =
                Math.pow((1.01 * 1.02 * 0.99), 1.0 / 3) - 1;

        assertTrue(result.isPresent());
        assertEquals(expected, result.get(), 1e-10);
    }

    @Test
    void calculateAverageDailyGrowth_singleValue_shouldReturnThatValue() {
        List<Double> dailyReturns = List.of(0.05);

        Optional<Double> result =
                analysisService.calculateAverageDailyGrowth(dailyReturns);

        assertTrue(result.isPresent());
        assertEquals(0.05, result.get(), 1e-10);
    }

    @Test
    void calculateAverageDailyGrowth_emptyList_shouldReturnEmpty() {
        List<Double> dailyReturns = List.of();

        Optional<Double> result =
                analysisService.calculateAverageDailyGrowth(dailyReturns);

        assertTrue(result.isEmpty());
    }

    @Test
    void calculateVolatility_singleValue_shouldReturnEmpty() {
        List<Double> dailyReturns = List.of(0.01);

        Optional<Double> result =
                analysisService.calculateVolatility(dailyReturns);

        assertTrue(result.isEmpty());
    }

    @Test
    void calculateVolatility_shouldCalculateSampleStandardDeviation() {
        List<Double> dailyReturns = List.of(0.01, 0.02, 0.03);

        double mean = (0.01 + 0.02 + 0.03) / 3;
        double variance =
                (Math.pow(0.01 - mean, 2)
                        + Math.pow(0.02 - mean, 2)
                        + Math.pow(0.03 - mean, 2)) / 2;

        double expected = Math.sqrt(variance);

        Optional<Double> result =
                analysisService.calculateVolatility(dailyReturns);

        assertTrue(result.isPresent());
        assertEquals(expected, result.get(), 1e-10);
    }

    @Test
    void calculateSharpeRatio_insufficientData_shouldReturnEmpty() {
        List<Double> dailyReturns = List.of(0.01);

        Optional<Double> result =
                analysisService.calculateSharpeRatio(dailyReturns);

        assertTrue(result.isEmpty());
    }

    @Test
    void calculateSharpeRatio_zeroVolatility_shouldReturnEmpty() {
        List<Double> dailyReturns = List.of(0.01, 0.01, 0.01);

        Optional<Double> result =
                analysisService.calculateSharpeRatio(dailyReturns);

        assertTrue(result.isEmpty());
    }

    @Test
    void calculateSharpeRatio_shouldCalculateCorrectly() {
        List<Double> dailyReturns = List.of(0.01, 0.02, -0.01, 0.015);

        double dailyRiskFreeRate = 0.03 / 252;

        List<Double> excessReturns = dailyReturns.stream()
                .map(r -> r - dailyRiskFreeRate)
                .toList();

        double meanExcessReturn = excessReturns.stream()
                .mapToDouble(Double::doubleValue)
                .average()
                .orElseThrow();

        double volatility =
                analysisService.calculateVolatility(dailyReturns).orElseThrow();

        double expected = meanExcessReturn / volatility;

        Optional<Double> result =
                analysisService.calculateSharpeRatio(dailyReturns);

        assertTrue(result.isPresent());
        assertEquals(expected, result.get(), 1e-10);
    }

    @Test
    void mean_shouldReturnAverage() {
        List<Double> values = List.of(1.0, 2.0, 3.0);

        double result = analysisService.mean(values);

        assertEquals(2.0, result);
    }

    @Test
    void mean_emptyList_shouldReturnZero() {
        List<Double> values = List.of();

        double result = analysisService.mean(values);

        assertEquals(0.0, result);
    }
}
