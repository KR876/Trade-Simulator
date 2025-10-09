package com.example.backend.authentication.service;

import com.example.backend.authentication.dto.AuthResponse;
import com.example.backend.authentication.exception.InvalidCredentialsException;
import com.example.backend.authentication.exception.UsernameTakenException;
import com.example.backend.authentication.model.User;
import com.example.backend.authentication.repository.UserRepository;
import io.jsonwebtoken.Jwts;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final PasswordEncoder passwordEncoder;
    private final SecretKey key;
    private final UserRepository userRepository;

    @Transactional
    public AuthResponse signup(String username, String password) {
        if (userRepository.findByUsername(username).isPresent()) {
            throw new UsernameTakenException();
        }
        String hashedPassword = passwordEncoder.encode(password);
        User user = new User();
        user.setUsername(username);
        user.setPassword(hashedPassword);

        userRepository.save(user);
        String token = generateToken(user);
        return new AuthResponse(token);
    }

    public AuthResponse login(String username, String password) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(InvalidCredentialsException::new);

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new InvalidCredentialsException();
        }

        String token = generateToken(user);
        return new AuthResponse(token);
    }

    public String generateToken(User user) {
        return Jwts.builder()
                .subject(user.getUsername())
                .claims(Map.of("userId", user.getId()))
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60 *24))
                .signWith(key)
                .compact();
    }

}
