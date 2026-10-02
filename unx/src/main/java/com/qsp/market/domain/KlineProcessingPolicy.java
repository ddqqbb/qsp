package com.qsp.market.domain;

/** Processing context, independent of source and channel. */
public enum KlineProcessingPolicy { LIVE, RECOVERY, IMPORT, REPLAY }
