package com.example.backend.stocks.model;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;

@Data
public class PortfolioValueHistoryPK implements Serializable {
    private Long user;
    private LocalDate date;
}
