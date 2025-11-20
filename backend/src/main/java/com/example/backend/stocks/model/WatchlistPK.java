package com.example.backend.stocks.model;

import lombok.Data;

import java.io.Serializable;

@Data
public class WatchlistPK implements Serializable {
    private Long user;
    private String stockSymbol;
}
