package com.qsp;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class BackendBaselineTest {

    @Test
    void applicationEntryPointUsesCanonicalPackage() {
        assertEquals("com.qsp", QspApplication.class.getPackageName());
    }
}
