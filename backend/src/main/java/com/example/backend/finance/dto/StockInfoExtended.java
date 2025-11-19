package com.example.backend.finance.dto;

import lombok.Data;

@Data
public class StockInfoExtended extends StockInfoSimple{
    private String sector;
    private String country;
}
