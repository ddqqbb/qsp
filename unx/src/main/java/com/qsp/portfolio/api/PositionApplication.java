package com.qsp.portfolio.api;

/** applied=false means the same opaque fact was already committed for this Position/kind. */
public record PositionApplication(PositionView position, boolean applied) { }
