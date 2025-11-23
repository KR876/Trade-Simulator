package com.example.backend.authentication.controller;

import com.example.backend.authentication.dto.UserResponse;
import com.example.backend.authentication.model.User;
import com.example.backend.authentication.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
@Tag(name = "User", description = "Operations related to authenticated user information")
public class UserController {

    private final UserService userService;

    @Operation(
            summary = "Get current user information",
            description = "Returns the authenticated user's basic information including balance."
    )
    @ApiResponse(
            responseCode = "200",
            description = "User information retrieved successfully"
    )
    @ApiResponse(
            responseCode = "401",
            description = "Unauthorized - user not authenticated",
            content = @Content(schema = @Schema(ref = "#/components/schemas/ErrorResponse"))
    )
    @GetMapping("/me")
    public UserResponse getCurrentUser(@AuthenticationPrincipal User user) {
        return userService.getUserInfo(user);
    }
}