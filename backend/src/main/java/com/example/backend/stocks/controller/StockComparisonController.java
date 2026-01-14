package com.example.backend.stocks.controller;

import com.example.backend.authentication.model.User;
import com.example.backend.stocks.dto.StockComparisonRequest;
import com.example.backend.stocks.dto.StockComparisonResponse;
import com.example.backend.stocks.service.StockComparisonService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/stocks")
@RequiredArgsConstructor
@Tag(name = "Stock Comparison", description = "Compare multiple stocks side-by-side")
public class StockComparisonController {

    private final StockComparisonService stockComparisonService;

    @Operation(
            summary = "Compare stocks",
            description = "Compare 2-5 stocks side-by-side with detailed metrics and user holdings information"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully compared stocks"),
            @ApiResponse(responseCode = "400", description = "Invalid request - must provide 2-5 stock identifiers"),
            @ApiResponse(responseCode = "401", description = "Unauthorized - user not authenticated")
    })
    @PostMapping("/compare")
    public StockComparisonResponse compareStocks(
            @Valid @RequestBody StockComparisonRequest request,
            @AuthenticationPrincipal User user
    ) {
        return stockComparisonService.compareStocks(request.getIdentifiers(), user);
    }
}