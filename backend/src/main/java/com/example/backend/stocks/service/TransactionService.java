package com.example.backend.stocks.service;

import com.example.backend.authentication.model.User;
import com.example.backend.stocks.dto.TransactionHistoryResponse;
import com.example.backend.stocks.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;

    public List<TransactionHistoryResponse> getTransactionHistory(User user) {
        return transactionRepository.findByUserOrderByTransactionDateDesc(user)
                .stream()
                .map(transaction -> new TransactionHistoryResponse(
                        transaction.getId(),
                        transaction.getStockSymbol().replace("yf:", ""),
                        transaction.getType(),
                        transaction.getQuantity(),
                        transaction.getPricePerShare(),
                        transaction.getTotalAmount(),
                        transaction.getTransactionDate()
                ))
                .collect(Collectors.toList());
    }
}