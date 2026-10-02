package com.qsp.market.internal.binance.error;

public final class BinanceMappingException extends IllegalArgumentException {
    public BinanceMappingException(String message) {
        super(message);
    }

    public BinanceMappingException(String message, Throwable cause) {
        super(message, cause);
    }
}
