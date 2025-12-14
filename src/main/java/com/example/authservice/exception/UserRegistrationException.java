package com.example.authservice.exception;

public class UserRegistrationException extends AuthException {
    public UserRegistrationException(String message, Throwable cause) {
        super(message, cause);
    }
}
