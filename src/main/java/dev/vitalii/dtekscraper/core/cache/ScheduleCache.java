package dev.vitalii.dtekscraper.core.cache;

import dev.vitalii.dtekscraper.web.dto.response.OutageScheduleResponse;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.concurrent.atomic.AtomicReference;

@Component
public class ScheduleCache {

    private final AtomicReference<OutageScheduleResponse> latestResponse = new AtomicReference<>();

    @Nullable
    public Instant getLastUpdatedAt() {
        final OutageScheduleResponse current = latestResponse.get();

        return current != null ? current.updatedAt() : null;
    }

    public boolean isNewer(@Nullable OutageScheduleResponse incoming) {
        if (incoming == null || incoming.updatedAt() == null) {
            return false;
        }

        final OutageScheduleResponse current = latestResponse.get();

        return current == null
                || current.updatedAt() == null
                || incoming.updatedAt().isAfter(current.updatedAt());
    }

    public void updateIfNewer(@Nullable OutageScheduleResponse incoming) {
        if (incoming == null || incoming.updatedAt() == null) {
            return;
        }

        latestResponse.accumulateAndGet(incoming, (current, next) -> {
            if (current == null || current.updatedAt() == null || next.updatedAt().isAfter(current.updatedAt())) {
                return next;
            }
            return current;
        });
    }
}
