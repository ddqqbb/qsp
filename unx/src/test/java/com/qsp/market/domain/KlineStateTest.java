package com.qsp.market.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class KlineStateTest {

    @Test
    void onlyOpenAndClosedExistAndClosedIsTerminal() {
        assertArrayEquals(new KlineState[] {KlineState.OPEN, KlineState.CLOSED}, KlineState.values());
        assertTrue(KlineState.OPEN.permits(KlineState.OPEN));
        assertTrue(KlineState.OPEN.permits(KlineState.CLOSED));
        assertTrue(KlineState.CLOSED.permits(KlineState.CLOSED));
        assertFalse(KlineState.CLOSED.permits(KlineState.OPEN));
        assertThrows(NullPointerException.class, () -> KlineState.OPEN.permits(null));
    }
}
