package com.qsp.trading.api;

import com.qsp.trading.domain.Fill;

/** Read-only view of an unapplied execution fact. Financial state may still be incomplete. */
public record FillView(Fill fact) { }
