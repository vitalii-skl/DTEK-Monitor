package dev.vitalii.dtekscraper.core.cache;

import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.concurrent.atomic.AtomicReference;

@Component
public class ScheduleCache {

    private final AtomicReference<Instant> lastUpdatedAt = new AtomicReference<>();


    @Nullable
    public Instant getLastUpdatedAt() {
        return lastUpdatedAt.get();
    }

    public boolean updateIfNewer(@Nullable Instant incomingUpdatedAt) {
        if (incomingUpdatedAt == null) {
            return false;
        }

        final Instant previous = lastUpdatedAt.getAndAccumulate(
                incomingUpdatedAt,
                (current, next) -> (current == null || next.isAfter(current)) ? next : current
        );

        return previous == null || incomingUpdatedAt.isAfter(previous);
    }
}
