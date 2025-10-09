package com.example.backend.authentication.exception;

public class InvalidCredentialsException extends RuntimeException {

    public InvalidCredentialsException() {
        super("Username or password is incorrect");
    }
}
