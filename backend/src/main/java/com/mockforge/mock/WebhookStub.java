package com.mockforge.mock;

public final class WebhookStub {
    public static final int MAX_DELAY_MS = 10000;
    public static final String STATUS = "accepted";

    private WebhookStub() {}

    public static int delayMs(Integer requested) {
        int delay = requested == null ? 0 : requested;
        if (delay <= 0) {
            return 0;
        }
        return Math.min(delay, MAX_DELAY_MS);
    }
}
