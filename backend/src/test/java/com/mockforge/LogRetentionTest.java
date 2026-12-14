package com.mockforge;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mockforge.log.LogRetention;
import com.mockforge.log.RequestLogEntity;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;

class LogRetentionTest {
    @Test
    void keepsLogsAtTheCutoffAndDropsOnlyOlderOnes() {
        Instant cutoff = Instant.parse("2026-12-14T06:00:00Z");
        RequestLogEntity older = log(cutoff.minusSeconds(1));
        RequestLogEntity exact = log(cutoff);
        RequestLogEntity newer = log(cutoff.plusSeconds(1));
        RequestLogEntity missing = log(null);
        List<RequestLogEntity> old = LogRetention.olderThan(List.of(older, exact, newer, missing), cutoff);
        assertEquals(List.of(older), old);
        assertTrue(LogRetention.olderThan(null, cutoff).isEmpty());
        assertTrue(LogRetention.olderThan(List.of(older), null).isEmpty());
    }

    private static RequestLogEntity log(Instant createdAt) {
        RequestLogEntity entity = new RequestLogEntity();
        entity.setCreatedAt(createdAt);
        return entity;
    }
}
