package com.example.backend.finance.yfinance;

import lombok.Data;

import java.util.List;

@Data
public class YFPopularData {
    private List<Quote> quotes;

    @Data
    public static class Quote {
        private String symbol;
        private String shortName;
        private Float regularMarketChange;
        private Float regularMarketChangePercent;
        private Float regularMarketPrice;
    }
}
