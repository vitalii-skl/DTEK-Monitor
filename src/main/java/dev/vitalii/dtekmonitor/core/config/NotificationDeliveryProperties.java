package dev.vitalii.dtekmonitor.core.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;
import java.util.List;

@ConfigurationProperties(prefix = "dtek.notifications.delivery")
public record NotificationDeliveryProperties(
        int batchSize,
        int maxAttempts,
        Duration leaseDuration,
        List<Duration> retryDelays
) {
    public NotificationDeliveryProperties {
        if (batchSize <= 0) {
            batchSize = 20;
        }

        if (maxAttempts <= 0) {
            maxAttempts = 5;
        }

        if (leaseDuration == null || leaseDuration.isNegative() || leaseDuration.isZero()) {
            leaseDuration = Duration.ofMinutes(2);
        }

        if (retryDelays == null || retryDelays.isEmpty()) {
            retryDelays = List.of(
                    Duration.ofMinutes(1),
                    Duration.ofMinutes(5),
                    Duration.ofMinutes(15),
                    Duration.ofMinutes(60)
            );
        } else {
            retryDelays = List.copyOf(retryDelays);
        }
    }
}
