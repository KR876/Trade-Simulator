package com.example.backend;

import io.jsonwebtoken.Jwts;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.testcontainers.containers.PostgreSQLContainer;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.Map;

public abstract class AbstractIntegrationTest {
    private static final PostgreSQLContainer<?> POSTGRESQL_CONTAINER;

    @Autowired
    private SecretKey jwtKey;

    static {
        POSTGRESQL_CONTAINER = new PostgreSQLContainer<>("postgres:18.1-alpine3.23");
        POSTGRESQL_CONTAINER.start();
    }

    @DynamicPropertySource
    static void addDatabaseProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRESQL_CONTAINER::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRESQL_CONTAINER::getUsername);
        registry.add("spring.datasource.password", POSTGRESQL_CONTAINER::getPassword);
    }

    public RequestPostProcessor testUser(Long id, String username) {
        String jwt = Jwts.builder()
                .subject(username)
                .claims(Map.of("userId", id))
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60 * 24))
                .signWith(jwtKey)
                .compact();
        return request -> {
            request.addHeader("Authorization", "Bearer " + jwt);
            return request;
        };
    }

    public RequestPostProcessor testUser1() {
        return testUser(1L, "testuser1");
    }

    public RequestPostProcessor testUser2() {
        return testUser(2L, "testuser2");
    }

    public RequestPostProcessor testUser3() {return testUser(3L, "testuser3");}
}
