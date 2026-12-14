package com.mockforge;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mockforge.mock.RateLimitGate;
import org.junit.jupiter.api.Test;

class RateLimitGateTest {
    @Test
    void allowsAFixedNumberOfHitsThenBlocks() {
        RateLimitGate gate = new RateLimitGate();
        assertTrue(gate.allow("12", 2));
        assertTrue(gate.allow("12", 2));
        assertFalse(gate.allow("12", 2));
        assertFalse(gate.allow("12", 2));
        assertTrue(gate.allow("13", 2));
        assertEquals("{\"error\":\"rate_limited\"}", RateLimitGate.BODY);
    }

    @Test
    void zeroNullAndBlankKeysDoNotBlock() {
        RateLimitGate gate = new RateLimitGate();
        assertTrue(gate.allow("12", 0));
        assertTrue(gate.allow("12", null));
        assertTrue(gate.allow("12", -1));
        assertTrue(gate.allow("  ", 1));
        assertTrue(gate.allow(null, 1));
        assertTrue(gate.allow("12", 1));
        assertFalse(gate.allow("12", 1));
    }
}
