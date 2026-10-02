package com.qsp.infrastructure.web;

public final class InvalidCursorException extends RuntimeException {

    public InvalidCursorException() {
        super("Invalid cursor");
    }
}
