package dev.vitalii.dtekscraper.core.cache;

import dev.vitalii.dtekscraper.web.dto.response.ScheduleResponse;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

@Component
public class ScheduleCache {

    private final AtomicReference<ScheduleResponse> latestResponse = new AtomicReference<>();


    @Nullable
    public Instant getLastPublishedAt() {
        final ScheduleResponse current = latestResponse.get();

        return current != null ? current.publishedAt() : null;
    }

    public Optional<ScheduleResponse> getActiveSchedule() {
        return Optional.ofNullable(latestResponse.get());
    }

    public boolean isNewer(@Nullable ScheduleResponse incoming) {
        if (incoming == null || incoming.publishedAt() == null) {
            return false;
        }

        final ScheduleResponse current = latestResponse.get();

        return current == null
                || current.publishedAt() == null
                || incoming.publishedAt().isAfter(current.publishedAt());
    }

    public void updateIfNewer(@Nullable ScheduleResponse incoming) {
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
