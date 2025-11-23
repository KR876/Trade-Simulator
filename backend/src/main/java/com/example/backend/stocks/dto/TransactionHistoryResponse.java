package com.example.backend.stocks.dto;

import com.example.backend.stocks.model.TransactionType;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class TransactionHistoryResponse {
    private Long id;
    private String stockSymbol;
    private TransactionType type;
    private Integer quantity;
    private BigDecimal pricePerShare;
    private BigDecimal totalValue;
    private LocalDateTime transactionDate;
}