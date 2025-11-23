package com.example.backend.authentication.service;

import com.example.backend.authentication.dto.UserResponse;
import com.example.backend.authentication.model.User;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    public UserResponse getUserInfo(User user) {
        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getBalance()
        );
    }
}