package com.example.backend.authentication.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class UserResponse {
    private Long id;
    private String username;
    private BigDecimal balance;
}