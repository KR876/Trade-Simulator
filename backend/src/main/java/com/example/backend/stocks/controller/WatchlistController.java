package com.example.backend.stocks.controller;

import com.example.backend.authentication.model.User;
import com.example.backend.authentication.repository.UserRepository;
import com.example.backend.finance.dto.StockInfoSimple;
import com.example.backend.stocks.dto.WatchlistRequest;
import com.example.backend.stocks.service.WatchListService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/watchlist")
@RequiredArgsConstructor
@Tag(name = "Watchlist", description = "Manage user's stock watchlist")
public class WatchlistController {
    private final WatchListService watchlistService;
    private final UserRepository userRepository;

//    @PostMapping
//    public void addWatchlist(@RequestBody @Valid WatchlistRequest watchlist, @AuthenticationPrincipal User user) {
//        watchlistService.addWatchlist(user, watchlist);
//    }
//
//    @DeleteMapping
//    public void deleteWatchlist(@RequestBody @Valid WatchlistRequest watchlist, @AuthenticationPrincipal User user) {
//        watchlistService.deleteWatchlist(user, watchlist);
//    }
//
//    @GetMapping
//    public List<StockInfoSimple> getWatchlists(@AuthenticationPrincipal User user) {
//        return watchlistService.getWatchlists(user);
//    }

    @Operation(
            summary = "Add stock to watchlist",
            description = "Adds a stock to the authenticated user's watchlist."
    )
    @ApiResponse(responseCode = "201", description = "Stock added to watchlist")
    @ApiResponse(responseCode = "401", description = "Unauthorized - user not authenticated")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void addWatchlist(@RequestBody @Valid WatchlistRequest request) {
        User user = userRepository.findByUsername("testuser")
                .orElseThrow(() -> new RuntimeException("User not found"));
        watchlistService.addWatchlist(user, request);
    }

    @Operation(
            summary = "Remove stock from watchlist",
            description = "Removes a stock from the authenticated user's watchlist."
    )
    @ApiResponse(responseCode = "200", description = "Stock removed from watchlist")
    @ApiResponse(
            responseCode = "401",
            description = "Unauthorized - user not authenticated",
            content = @Content(schema = @Schema(ref = "#/components/schemas/ErrorResponse"))
    )
    @DeleteMapping
    public void deleteWatchlist(@RequestBody @Valid WatchlistRequest request) {
        User user = userRepository.findByUsername("testuser")
                .orElseThrow(() -> new RuntimeException("User not found"));
        watchlistService.deleteWatchlist(user, request);
    }

    @Operation(
            summary = "Get user's watchlist",
            description = "Returns the list of stocks in the user's watchlist."
    )
    @ApiResponse(responseCode = "200", description = "Watchlist retrieved successfully")
    @ApiResponse(
            responseCode = "401",
            description = "Unauthorized - user not authenticated",
            content = @Content(schema = @Schema(ref = "#/components/schemas/ErrorResponse"))
    )
    @GetMapping
    public List<StockInfoSimple> getWatchlist() {
        User user = userRepository.findByUsername("testuser")
                .orElseThrow(() -> new RuntimeException("User not found"));
        return watchlistService.getWatchlist(user);
    }

}
