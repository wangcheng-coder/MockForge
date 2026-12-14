package com.mockforge;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.mockforge.mock.WebhookStub;
import org.junit.jupiter.api.Test;

class WebhookStubTest {
    @Test
    void capsTheCallbackDelayAndSkipsNonPositiveValues() {
        assertEquals(0, WebhookStub.delayMs(null));
        assertEquals(0, WebhookStub.delayMs(0));
        assertEquals(0, WebhookStub.delayMs(-5));
        assertEquals(50, WebhookStub.delayMs(50));
        assertEquals(WebhookStub.MAX_DELAY_MS, WebhookStub.delayMs(20_000));
        assertEquals("accepted", WebhookStub.STATUS);
    }
}
