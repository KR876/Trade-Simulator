package com.example.backend.finance.yfinance;

import lombok.Data;

import java.util.List;

@Data
public class YFHistoryData {
    List<Result> data;

    @Data
    public static class Result {
        public String Datetime;
        public Float Close;
    }
}
