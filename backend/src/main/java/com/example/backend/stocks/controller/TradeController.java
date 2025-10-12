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

/* public class TradeController {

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

The commented out code would work correctly, if the page checked for the current user that's logged in
Currently you can create an account and log in, but it won't show or check your user in the trade view,
this will be implemented later


 */

public class TradeController {

    private final TradeService tradeService;
    private final UserRepository userRepository;

    @PostMapping("/buy")
    public ResponseEntity<TradeResponse> buyStock(@RequestBody TradeRequest request) {

        // TEMPORARY: Always use "testuser" - no auth needed
        User user = userRepository.findByUsername("testuser")
                .orElseThrow(() -> new RuntimeException("User not found"));

        TradeResponse response = tradeService.buyStock(user, request);

        if (response.isSuccess()) {
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } else {
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/sell")
    public ResponseEntity<TradeResponse> sellStock(@RequestBody TradeRequest request) {

        // TEMPORARY: Always use "testuser" - no auth needed
        User user = userRepository.findByUsername("testuser")
                .orElseThrow(() -> new RuntimeException("User not found"));

        TradeResponse response = tradeService.sellStock(user, request);

        if (response.isSuccess()) {
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } else {
            return ResponseEntity.badRequest().body(response);
        }
    }
}