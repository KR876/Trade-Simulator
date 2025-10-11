package com.example.backend.finance.dto;

import lombok.Data;

import java.util.List;

@Data
public class StockHistory {
    public List<String> timestamps;
    public List<Float> closePrices;
}
