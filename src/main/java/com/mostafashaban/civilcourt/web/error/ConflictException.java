package com.mostafashaban.civilcourt.web.error;

/** Thrown when the request is well formed but clashes with the current state (HTTP 409). */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
