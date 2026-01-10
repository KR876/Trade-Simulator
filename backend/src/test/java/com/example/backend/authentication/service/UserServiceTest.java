package com.example.backend.authentication.service;

import com.example.backend.authentication.model.User;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static com.example.backend.AssertUtil.assertBigDecimalClose;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class UserServiceTest {

    @Test
    void getUserInfo() {
        UserService userService = new UserService();
        User user = User.builder()
                .id(1L)
                .username("testuser")
                .balance(BigDecimal.valueOf(1000.0))
                .build();

        var userInfo = userService.getUserInfo(user);
        assertNotNull(userInfo);
        assertEquals(1L, userInfo.getId());
        assertEquals("testuser", userInfo.getUsername());
        assertBigDecimalClose(1000.0, userInfo.getBalance());
    }
}