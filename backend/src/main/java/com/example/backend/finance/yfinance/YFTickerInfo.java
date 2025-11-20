package com.example.backend.finance.yfinance;

import lombok.Data;

@Data
public class YFTickerInfo {
    public Info info;

    @Data
    public static class Info {
        public String symbol;
        public String shortName;
        public Float regularMarketChange;
        public Float regularMarketChangePercent;
        public Float regularMarketPrice;
        public String sector;
        public String country;
    }
}
