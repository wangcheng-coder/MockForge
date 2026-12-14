package com.mockforge.log;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public final class LogRetention {
    private LogRetention() {}

    public static List<RequestLogEntity> olderThan(List<RequestLogEntity> logs, Instant cutoff) {
        if (logs == null || cutoff == null) {
            return List.of();
        }
        List<RequestLogEntity> old = new ArrayList<>();
        for (RequestLogEntity log : logs) {
            if (log != null && log.getCreatedAt() != null && log.getCreatedAt().isBefore(cutoff)) {
                old.add(log);
            }
        }
        return old;
    }
}
