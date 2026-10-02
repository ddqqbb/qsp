package com.qsp.infrastructure.web;

public final class InvalidPageSizeException extends RuntimeException {

    public InvalidPageSizeException() {
        super("Invalid page size");
    }
}
