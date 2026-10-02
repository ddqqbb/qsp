package com.qsp;

import com.qsp.infrastructure.web.CursorToken;
import com.qsp.infrastructure.web.InvalidCursorException;
import com.qsp.infrastructure.web.InvalidPageSizeException;
import com.qsp.infrastructure.web.InvalidRevisionException;
import com.qsp.infrastructure.web.PageSize;
import com.qsp.infrastructure.web.Revision;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ApiPrimitivesTest {

    @Test
    void cursorRejectsTamperingAndUnsupportedVersion() {
        String token = CursorToken.encode("sort|tie-breaker").value();
        assertEquals("sort|tie-breaker", CursorToken.decode(token));
        assertThrows(InvalidCursorException.class, () -> CursorToken.decode(token.replace("v1.", "v2.")));
        int digestStart = token.lastIndexOf('.') + 1;
        char replacement = token.charAt(digestStart) == 'A' ? 'B' : 'A';
        assertThrows(InvalidCursorException.class,
                () -> CursorToken.decode(token.substring(0, digestStart) + replacement
                        + token.substring(digestStart + 1)));
        assertThrows(InvalidCursorException.class, () -> CursorToken.decode("x".repeat(2000)));
    }

    @Test
    void revisionAndPageSizeHaveExplicitBounds() {
        assertEquals(0, new Revision(0).value());
        assertEquals(Long.MAX_VALUE, new Revision(Long.MAX_VALUE).value());
        assertThrows(InvalidRevisionException.class, () -> new Revision(-1));
        assertEquals(50, PageSize.of(null).value());
        assertEquals(200, PageSize.of(200).value());
        assertThrows(InvalidPageSizeException.class, () -> new PageSize(0));
        assertThrows(InvalidPageSizeException.class, () -> PageSize.of(201));
    }
}
