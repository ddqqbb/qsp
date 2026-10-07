package com.qsp.portfolio.application;

import com.qsp.portfolio.api.PositionCommands;
import java.util.function.Function;

/** Internal persistence port. Application chooses the transaction's full work unit. */
public interface PositionStore extends PositionCommands {
    <T> T inTransaction(Function<PositionStore, T> work);
}
