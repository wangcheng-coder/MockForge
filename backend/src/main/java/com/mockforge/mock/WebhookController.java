package com.mockforge.mock;

import java.util.Map;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/projects/{projectId}/webhooks")
public class WebhookController {
    @PostMapping("/callback")
    public Map<String, Object> callback(@PathVariable Long projectId, @RequestParam(required = false) Integer delayMs)
            throws InterruptedException {
        int wait = WebhookStub.delayMs(delayMs);
        if (wait > 0) {
            Thread.sleep(wait);
        }
        return Map.of("status", WebhookStub.STATUS, "delayMs", wait, "projectId", projectId);
    }
}
