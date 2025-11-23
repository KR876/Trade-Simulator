package com.example.backend.stocks.controller;

import com.example.backend.authentication.model.User;
import com.example.backend.stocks.dto.TransactionHistoryResponse;
import com.example.backend.stocks.service.TransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;

    @GetMapping
    public List<TransactionHistoryResponse> getTransactionHistory(
            @AuthenticationPrincipal User user) {
        return transactionService.getTransactionHistory(user);
    }
}