package com.example.backend.finance.yfinance;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
public class YFHistoryData {
    List<Result> data;

    @Data
    public static class Result {
        @JsonProperty("Datetime")
        private String datetime;

        @JsonProperty("Close")
        private Float close;
    }
}
