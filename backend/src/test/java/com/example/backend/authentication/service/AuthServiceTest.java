package com.example.backend.authentication.service;

import com.example.backend.authentication.dto.AuthResponse;
import com.example.backend.authentication.exception.InvalidCredentialsException;
import com.example.backend.authentication.exception.UsernameTakenException;
import com.example.backend.authentication.model.User;
import com.example.backend.authentication.repository.UserRepository;
import io.jsonwebtoken.Jwts;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import javax.crypto.SecretKey;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.verify;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {
    @Spy
    private PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Spy
    private SecretKey secretKey = Jwts.SIG.HS256.key().build();

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private AuthService authService;

    @Test
    void signupNewUser() {
        // given
        given(userRepository.findByUsername("testuser")).willReturn(Optional.empty());
        given(userRepository.save(org.mockito.ArgumentMatchers.any(User.class)))
                .willAnswer(invocation -> {
                    User user = invocation.getArgument(0);
                    user.setId(1L);
                    return user;
                });

        // when
        AuthResponse response = authService.signup("testuser", "testpassword");

        // then
        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());

        User savedUser = userCaptor.getValue();
        assertEquals("testuser", savedUser.getUsername());
        assertTrue(passwordEncoder.matches("testpassword", savedUser.getPassword()));

        assertNotNull(response);
        assertNotNull(response.getToken());
    }

    @Test
    void signupNewUserDuplicate() {
        // given
        User user = User.builder()
                .id(1L)
                .username("testuser")
                .password(passwordEncoder.encode("testpassword"))
                .build();
        given(userRepository.findByUsername("testuser")).willReturn(Optional.of(user));

        // when, then
        assertThrows(UsernameTakenException.class, () -> {
            authService.signup("testuser", "anotherpassword");
        });
    }

    @Test
    void loginUserCorrectPassword() {
        // given
        User user = User.builder()
                .id(1L)
                .username("testuser")
                .password(passwordEncoder.encode("testpassword"))
                .build();
        given(userRepository.findByUsername("testuser")).willReturn(Optional.of(user));

        // when
        AuthResponse response = authService.login("testuser", "testpassword");

        // then
        assertNotNull(response);
        assertNotNull(response.getToken());
    }

    @Test
    void loginUserBadPassword() {
        // given
        User user = User.builder()
                .id(1L)
                .username("testuser")
                .password(passwordEncoder.encode("testpassword"))
                .build();
        given(userRepository.findByUsername("testuser")).willReturn(Optional.of(user));

        // when, then
        assertThrows(InvalidCredentialsException.class, () -> {
            authService.login("testuser", "anotherpassword");
        });
    }
}