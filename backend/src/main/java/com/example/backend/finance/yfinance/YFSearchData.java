package com.example.backend.finance.yfinance;

import lombok.Data;

import java.util.List;

@Data
public class YFSearchData {
    List<Result> data;

    @Data
    public static class Result {
        public String symbol;
        public Float regularMarketChange;
        public Float regularMarketPercentChange;
        public Float regularMarketPrice;
        public String shortName;
    }
}
