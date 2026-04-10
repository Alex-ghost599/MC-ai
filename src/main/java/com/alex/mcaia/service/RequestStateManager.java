package com.alex.mcaia.service;

import java.util.concurrent.atomic.AtomicBoolean;

public final class RequestStateManager {
    private final AtomicBoolean inFlight = new AtomicBoolean(false);

    public boolean tryAcquire() {
        return inFlight.compareAndSet(false, true);
    }

    public void release() {
        inFlight.set(false);
    }

    public boolean isInFlight() {
        return inFlight.get();
    }
}
