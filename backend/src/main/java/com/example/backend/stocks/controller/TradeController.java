package com.example.backend.stocks.controller;

import com.example.backend.authentication.model.User;
import com.example.backend.stocks.dto.TradeRequest;
import com.example.backend.stocks.dto.TradeResponse;
import com.example.backend.stocks.service.TradeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/trade")
@CrossOrigin(origins = "http://localhost:5173")
@RequiredArgsConstructor
@Tag(name = "Trade", description = "Operations related to buying and selling stocks")
public class TradeController {

    private final TradeService tradeService;

    @Operation(
            summary = "Buy stocks",
            description = "Allows a user to buy a specified quantity of a stock."
    )
    @ApiResponse(responseCode = "201", description = "The stock was successfully purchased.")
    @PostMapping("/buy")
    public ResponseEntity<TradeResponse> buyStock(
            @AuthenticationPrincipal User user,
            @RequestBody TradeRequest request) {

        TradeResponse response = tradeService.buyStock(user, request);

        if (response.isSuccess()) {
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } else {
            return ResponseEntity.badRequest().body(response);
        }
    }

    @Operation(
            summary = "Sell stocks",
            description = "Allows a user to sell a specified quantity of a stock."
    )
    @ApiResponse(responseCode = "201", description = "The stock was successfully sold.")
    @PostMapping("/sell")
    public ResponseEntity<TradeResponse> sellStock(
            @AuthenticationPrincipal User user,
            @RequestBody TradeRequest request) {

        TradeResponse response = tradeService.sellStock(user, request);

        if (response.isSuccess()) {
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } else {
            return ResponseEntity.badRequest().body(response);
        }
    }
}
