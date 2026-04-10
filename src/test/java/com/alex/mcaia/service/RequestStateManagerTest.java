package com.alex.mcaia.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RequestStateManagerTest {
    @Test
    void allowsOnlySingleInFlightRequest() {
        RequestStateManager manager = new RequestStateManager();

        assertTrue(manager.tryAcquire());
        assertFalse(manager.tryAcquire());
        assertTrue(manager.isInFlight());

        manager.release();

        assertTrue(manager.tryAcquire());
    }
}
