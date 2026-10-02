package com.qsp.infrastructure.web;

public final class InvalidRevisionException extends RuntimeException {

    public InvalidRevisionException() {
        super("Invalid revision");
    }
}
