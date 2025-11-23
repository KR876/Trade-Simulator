package com.example.backend.authentication.controller;

import com.example.backend.authentication.dto.UserResponse;
import com.example.backend.authentication.model.User;
import com.example.backend.authentication.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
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
@Tag(name = "User", description = "Operations related to user information")
public class UserController {

    private final UserService userService;

    @Operation(
            summary = "Get current user information",
            description = "Retrieves information about the currently authenticated user."
    )
    @ApiResponse(responseCode = "200", description = "Successfully retrieved user information")
    @GetMapping("/me")
    public UserResponse getCurrentUser(@AuthenticationPrincipal User user) {
        return userService.getUserInfo(user);
    }
}