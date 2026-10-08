package com.fleettrack.api.auth;

public class ConflictException extends RuntimeException {
    public ConflictException(String message) {
        super(message);
    }
}