package com.qsp.portfolio.api;

import java.util.OptionalInt;
import java.util.UUID;

/** A controlled local policy source supplies capacity; implementations must not perform network I/O. */
public interface PositionCapacityAuthority {
    OptionalInt maxActivePositions(UUID portfolioId);
}
