package com.example.backend.authentication.controller;

import com.example.backend.authentication.dto.AuthRequest;
import com.example.backend.authentication.dto.AuthResponse;
import com.example.backend.authentication.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/public/")
public class AuthController {
    private final AuthService authService;

    @PostMapping("signup")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse signup(@Valid @RequestBody AuthRequest request) {
        return authService.signup(request.getUsername(), request.getPassword());
    }

    @PostMapping("login")
    public AuthResponse login(@Valid @RequestBody AuthRequest request) {
        return authService.login(request.getUsername(), request.getPassword());
    }
}
