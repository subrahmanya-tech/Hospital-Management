package com.subrahmanya.hospitalmanagement.exception;

public class DatabaseConflictException extends RuntimeException {

    public DatabaseConflictException(String message) {
        super(message);
    }
}
