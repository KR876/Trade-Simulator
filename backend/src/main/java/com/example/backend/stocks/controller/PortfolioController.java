package com.example.backend.stocks.controller;

import com.example.backend.authentication.model.User;
import com.example.backend.stocks.dto.PortfolioHistoryResponse;
import com.example.backend.stocks.dto.PortfolioMetricsResponse;
import com.example.backend.stocks.dto.PortfolioResponse;
import com.example.backend.stocks.service.AnalysisService;
import com.example.backend.stocks.service.PortfolioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/portfolio")
@Tag(name = "Portfolio", description = "Operations related to user investment portfolio")
public class PortfolioController {

    private final PortfolioService portfolioService;

    @Operation(
            summary = "Get current user's portfolio",
            description = "Returns the portfolio details for the authenticated user."
    )
    @ApiResponse(responseCode = "200", description = "Portfolio retrieved successfully")
    @ApiResponse(
            responseCode = "401",
            description = "Unauthorized - user not authenticated",
            content = @Content(schema = @Schema(ref = "#/components/schemas/ErrorResponse"))
    )
    @GetMapping("")
    public PortfolioResponse getPortfolio(@AuthenticationPrincipal User user) {
        return portfolioService.getPortfolio(user);
    }

    @Operation(
            summary = "Get current user's portfolio history",
            description = "Returns the historic data of the authenticated user's portfolio. (daily values over last 30 days)"
    )
    @ApiResponse(responseCode = "200", description = "Portfolio history retrieved successfully")
    @ApiResponse(
            responseCode = "401",
            description = "Unauthorized - user not authenticated",
            content = @Content(schema = @Schema(ref = "#/components/schemas/ErrorResponse"))
    )
    @GetMapping("/history")
    public PortfolioHistoryResponse getPortfolioHistory(@AuthenticationPrincipal User user) {
        return portfolioService.getPortfolioHistory(user);
    }

    @Operation(summary = "Get portfolio metrics",
            description = "Calculates and returns key portfolio metrics such as average daily growth, volatility, and Sharpe ratio for the authenticated user over the last 30 days.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved portfolio metrics"),
            @ApiResponse(responseCode = "401", description = "Unauthorized - user not authenticated")
    })
    @GetMapping("/metrics")
    public PortfolioMetricsResponse  getPortfolioMetrics(@AuthenticationPrincipal User user) {
        return portfolioService.calculateMetrics(user);
    }
}
