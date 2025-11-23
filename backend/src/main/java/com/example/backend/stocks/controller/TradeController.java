package com.example.backend.stocks.controller;

import com.example.backend.authentication.model.User;
import com.example.backend.stocks.dto.TradeRequest;
import com.example.backend.stocks.dto.TradeResponse;
import com.example.backend.stocks.service.TradeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import com.example.backend.authentication.repository.UserRepository;

@RestController
@RequestMapping("/api/trade")
@CrossOrigin(origins = "http://localhost:5173")
@RequiredArgsConstructor

public class TradeController {

    private final TradeService tradeService;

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
