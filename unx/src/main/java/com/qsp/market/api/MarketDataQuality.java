package com.qsp.market.api;

/** Assessed market-data quality, independent of transport and readiness. */
public enum MarketDataQuality { UNKNOWN, HEALTHY, STALE, GAP_DETECTED, RECOVERING, INCONSISTENT }
