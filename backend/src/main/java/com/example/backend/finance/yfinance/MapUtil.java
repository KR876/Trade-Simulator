package com.example.backend.finance.yfinance;

public class MapUtil {
    private MapUtil() {
        throw new IllegalStateException("Utility class");
    }

    public static String symbolToIdent(String symbol) {
        return "yf:" + symbol;
    }
}
