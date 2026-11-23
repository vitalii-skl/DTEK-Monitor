package dev.vitalii.dtekscraper.core.cache;

import dev.vitalii.dtekscraper.web.dto.response.OutageScheduleResponse;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

@Component
public class ScheduleCache {

    private final AtomicReference<OutageScheduleResponse> latestResponse = new AtomicReference<>();

    @Nullable
    public Instant getLastPublishedAt() {
        final OutageScheduleResponse current = latestResponse.get();

        return current != null ? current.publishedAt() : null;
    }

    public Optional<OutageScheduleResponse> getActiveSchedule() {
        return Optional.ofNullable(latestResponse.get());
    }

    public boolean isNewer(@Nullable OutageScheduleResponse incoming) {
        if (incoming == null || incoming.publishedAt() == null) {
            return false;
        }

        final OutageScheduleResponse current = latestResponse.get();

        return current == null
                || current.publishedAt() == null
                || incoming.publishedAt().isAfter(current.publishedAt());
    }

    public void updateIfNewer(@Nullable OutageScheduleResponse incoming) {
        if (incoming == null || incoming.publishedAt() == null) {
            return;
        }

        latestResponse.accumulateAndGet(incoming, (current, next) -> {
            if (current == null || current.publishedAt() == null || next.publishedAt().isAfter(current.publishedAt())) {
                return next;
            }
            return current;
        });
    }
}
