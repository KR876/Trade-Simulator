package com.example.backend.finance.yfinance;

import lombok.Data;

@Data
public class YFTickerInfo {
    private Info info;

    @Data
    public static class Info {
        private String symbol;
        private String shortName;
        private Float regularMarketChange;
        private Float regularMarketChangePercent;
        private Float regularMarketPrice;
        private String sector;
        private String country;
    }
}
