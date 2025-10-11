package com.example.backend.finance.yfinance;

public class MapUtil {
    public static String symbolToIdent(String symbol) {
        return "yf:" + symbol;
    }
}
