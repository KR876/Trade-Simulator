package com.example.backend.stocks.mapper;

import com.example.backend.stocks.dto.TradeResponse;
import com.example.backend.stocks.model.Transaction;
import com.example.backend.stocks.model.TransactionType;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.math.BigDecimal;

@Mapper(componentModel = "spring")
public interface TradeMapper {

    @Mapping(source = "transaction.stockSymbol", target = "stockSymbol")
    @Mapping(source = "transaction.quantity", target = "quantity")
    @Mapping(source = "transaction.pricePerShare", target = "pricePerShare")
    @Mapping(source = "transaction.totalAmount", target = "totalAmount")
    @Mapping(source = "newBalance", target = "newBalance")
    @Mapping(target = "success", constant = "true")
    @Mapping(target = "message", expression = "java(buildMessage(transaction))")
    TradeResponse toTradeResponse(Transaction transaction, BigDecimal newBalance);

    default String buildMessage(Transaction transaction) {
        String action = transaction.getType() == TransactionType.BUY ? "bought" : "sold";
        String symbol = transaction.getStockSymbol().replace("yf:", "");
        return "Successfully " + action + " " +
                transaction.getQuantity() + " shares of " + symbol;
    }
}