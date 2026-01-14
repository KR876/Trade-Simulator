package com.example.backend.stocks.controller;

import com.example.backend.authentication.model.User;
import com.example.backend.stocks.dto.TradeStatisticsResponse;
import com.example.backend.stocks.dto.TransactionHistoryResponse;
import com.example.backend.stocks.service.TransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
@Tag(name = "Transactions", description = "View transaction history and trade records")
public class TransactionController {

    private final TransactionService transactionService;

    @Operation(
            summary = "Get transaction history",
            description = "Returns the complete transaction history for the authenticated user, ordered by date (newest first)."
    )
    @ApiResponse(
            responseCode = "200",
            description = "Transaction history retrieved successfully"
    )
    @ApiResponse(
            responseCode = "401",
            description = "Unauthorized - user not authenticated",
            content = @Content(schema = @Schema(ref = "#/components/schemas/ErrorResponse"))
    )
    @GetMapping
    public List<TransactionHistoryResponse> getTransactionHistory(
            @AuthenticationPrincipal User user) {
        return transactionService.getTransactionHistory(user);
    }

    @Operation(
            summary = "Get trade statistics",
            description = "Returns trading performance statistics including win rate, profitable/unprofitable trades, and more."
    )
    @ApiResponse(
            responseCode = "200",
            description = "Trade statistics retrieved successfully"
    )
    @ApiResponse(
            responseCode = "401",
            description = "Unauthorized - user not authenticated",
            content = @Content(schema = @Schema(ref = "#/components/schemas/ErrorResponse"))
    )
    @GetMapping("/statistics")
    public ResponseEntity<TradeStatisticsResponse> getTradeStatistics(
        @AuthenticationPrincipal User user) {
        TradeStatisticsResponse statistics = transactionService.getTradeStatistics(user);
        return ResponseEntity.ok(statistics);
    }
}