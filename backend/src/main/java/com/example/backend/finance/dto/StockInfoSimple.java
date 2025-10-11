package com.example.backend.finance.dto;

import lombok.Data;

@Data
public class StockInfoSimple {
    public String identifier;
    public String ticker;
    public String name;

    public Float marketPrice;
    public Float change;
    public Float changePercent;
}
