package com.example.backend.stocks.controller;

import com.example.backend.authentication.model.User;
import com.example.backend.authentication.repository.UserRepository;
import com.example.backend.stocks.dto.PortfolioResponse;
import com.example.backend.stocks.model.Portfolio;
import com.example.backend.stocks.service.PortfolioService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/portfolio")
public class PortfolioController {

    private final PortfolioService portfolioService;
    private final UserRepository userRepository;

//    public PortfolioResponse getPortfolio(@AuthenticationPrincipal User user){
//        return portfolioService.getPortfolio(user);
//    }

     @GetMapping("")
     public PortfolioResponse getPortfolio(){

         User user = userRepository.findByUsername("testuser")
                 .orElseThrow(() -> new RuntimeException("User not found"));

         return portfolioService.getPortfolio(user);
     }
}
