package com.example.backend.finance.yfinance;

import lombok.Data;

import java.util.List;

@Data
public class YFPopularData {
    public List<Quote> quotes;

    @Data
    public static class Quote {
        public String symbol;
        public String shortName;
        public Float regularMarketChange;
        public Float regularMarketChangePercent;
        public Float regularMarketPrice;
    }
}
