package com.qsp.market.api;

/** Transport connection only; CONNECTED does not imply READY. */
public enum MarketConnectionState { DISCONNECTED, CONNECTING, CONNECTED, RECONNECTING, FAILED }
