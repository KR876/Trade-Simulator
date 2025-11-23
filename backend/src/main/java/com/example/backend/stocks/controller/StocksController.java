package com.example.backend.stocks.controller;

import com.example.backend.finance.dto.StockInfoSimple;
import com.example.backend.stocks.dto.StockInfoAndHistoryDto;
import com.example.backend.stocks.service.StockService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/public/stocks")
@Tag(name = "Stocks", description = "Operations related to stock information and history")
public class StocksController {
    private final StockService stockService;

    @Operation(
            summary = "Search for stocks",
            description = "Searches for stocks based on a query string. The query must be at least 3 characters long."
    )
    @ApiResponse(responseCode = "200", description = "Stocks retrieved successfully")
    @GetMapping("/search")
    public List<StockInfoSimple> searchStocks(
            @Parameter(description = "The search query")
            @RequestParam("q") String query
    ) {
        try {
            return stockService.searchStocks(query);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage(), e);
        }
    }

    @Operation(
            summary = "Get popular stocks",
            description = "Retrieves a list of popular stocks."
    )
    @ApiResponse(responseCode = "200", description = "Popular stocks retrieved successfully")
    @GetMapping("/popular")
    public List<StockInfoSimple> popular() {
        return stockService.getPopularStocks();
    }

    @Operation(
            summary = "Get stock information and history",
            description = "Retrieves detailed information and historical data for a specific stock identified by its identifier."

    )
    @ApiResponse(responseCode = "200", description = "Stock information and history retrieved successfully")
    @GetMapping("/history/{identifier}")
    public StockInfoAndHistoryDto getHistory(
            @Parameter(description = "The unique identifier of the stock")
            @PathVariable String identifier
    ) {
        return stockService.getStockHistory(identifier);
    }
}
