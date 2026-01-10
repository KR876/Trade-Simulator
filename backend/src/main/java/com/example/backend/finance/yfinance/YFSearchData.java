package com.example.backend.finance.yfinance;

import lombok.Data;

import java.util.List;

@Data
public class YFSearchData {
    private List<Result> data;

    @Data
    public static class Result {
        private String symbol;
        private Float regularMarketChange;
        private Float regularMarketPercentChange;
        private Float regularMarketPrice;
        private String shortName;
    }
}
