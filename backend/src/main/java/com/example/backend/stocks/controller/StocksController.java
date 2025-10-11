package com.example.backend.stocks.controller;

import com.example.backend.finance.dto.StockInfoSimple;
import com.example.backend.stocks.dto.StockInfoAndHistoryDto;
import com.example.backend.stocks.service.StockService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/public/stocks")
public class StocksController {
    private final StockService stockService;

    @GetMapping("/search")
    public List<StockInfoSimple> searchStocks(@RequestParam("q") String query) {
        try {
            return stockService.searchStocks(query);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage(), e);
        }
    }

    @GetMapping("/popular")
    public List<StockInfoSimple> popular() {
        return stockService.getPopularStocks();
    }

    @GetMapping("/history/{identifier}")
    public StockInfoAndHistoryDto getHistory(@PathVariable String identifier) {
        return stockService.getStockHistory(identifier);
    }
}
