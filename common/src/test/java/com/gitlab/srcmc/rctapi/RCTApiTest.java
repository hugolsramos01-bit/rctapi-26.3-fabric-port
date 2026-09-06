package com.gitlab.srcmc.rctapi;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class RCTApiTest {
    /**
     * Tests initialization of systems.
     */
    @Test
    void testSystemsInit() {
        Assertions.assertInstanceOf(ModCommon.class, new ModCommon());
    }
}