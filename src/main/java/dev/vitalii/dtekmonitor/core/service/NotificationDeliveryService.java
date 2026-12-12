package dev.vitalii.dtekmonitor.core.service;

import dev.vitalii.dtekmonitor.core.config.NotificationDeliveryProperties;
import dev.vitalii.dtekmonitor.core.entity.NotificationDelivery;
import dev.vitalii.dtekmonitor.core.entity.NotificationPayload;
import dev.vitalii.dtekmonitor.core.model.NotificationEventType;
import dev.vitalii.dtekmonitor.core.repository.NotificationDeliveryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;

@Log4j2
@RequiredArgsConstructor
@Service
public class NotificationDeliveryService {

    private static final int MAX_ERROR_LENGTH = 1000;

    private final NotificationDeliveryRepository notificationDeliveryRepository;
    private final NotificationDeliveryProperties notificationDeliveryProperties;
    private final ObjectMapper objectMapper;
    private final Clock clock;


    @Transactional
    public void enqueue(
            Long subscriptionId,
            NotificationEventType eventType,
            String dedupKey,
            NotificationPayload payload,
            Instant expiresAt) {
        final Instant now = clock.instant();
        final String payloadJson = objectMapper.writeValueAsString(payload);

        final int inserted = notificationDeliveryRepository.insertIgnore(
                subscriptionId,
                eventType.name(),
                dedupKey,
                payloadJson,
                expiresAt,
                now
        );

        if (inserted == 0) {
            log.debug(
                    "Skipped duplicate notification delivery: subscriptionId={}, eventType={}, dedupKey={}",
                    subscriptionId, eventType, dedupKey
            );
        }
    }

    @Transactional
    public List<NotificationDelivery> claimDueBatch() {
        final Instant now = clock.instant();
        final Instant leaseUntil = now.plus(notificationDeliveryProperties.leaseDuration());

        final int expired = notificationDeliveryRepository.expireOverdue(now);

        if (expired > 0) {
            log.info("Marked {} notification deliveries as EXPIRED", expired);
        }

        final int exhausted = notificationDeliveryRepository.markExhaustedLeasesDead(now, notificationDeliveryProperties.maxAttempts());
        if (exhausted > 0) {
            log.warn("Marked {} notification deliveries as DEAD after exhausted lease attempts", exhausted);
        }

        final List<NotificationDelivery> claimed = notificationDeliveryRepository.claimDueBatch(
                now, leaseUntil, notificationDeliveryProperties.maxAttempts(), notificationDeliveryProperties.batchSize()
        );
        if (!claimed.isEmpty()) {
            log.debug("Claimed {} due notification deliveries with lease until {}", claimed.size(), leaseUntil);
        }

        return claimed;
    }

    @Transactional
    public void markSent(Long deliveryId) {
        final int updated = notificationDeliveryRepository.markSent(deliveryId, clock.instant());

        if (updated == 0) {
            log.debug("Skipped marking notification delivery as SENT (already finished): id={}", deliveryId);
        }
    }

    @Transactional
    public void recordFailure(Long deliveryId, int claimedAttemptCount, boolean retryable, String errorMessage) {
        final Instant now = clock.instant();
        final String sanitizedError = truncateError(errorMessage);

        if (!retryable || claimedAttemptCount >= notificationDeliveryProperties.maxAttempts()) {
            markDeadInternal(deliveryId, claimedAttemptCount, sanitizedError, now);
            return;
        }

        final Duration delay = resolveRetryDelay(claimedAttemptCount);
        final Instant nextRetryAt = now.plus(delay);

        final int updated = notificationDeliveryRepository.markFailed(deliveryId, claimedAttemptCount, nextRetryAt, sanitizedError, now);

        if (updated == 0) {
            log.debug("Skipped stale FAILED transition for notification delivery: id={}, attempt={}", deliveryId, claimedAttemptCount);
        }
    }

    @Transactional
    public void markDead(Long deliveryId, int claimedAttemptCount, String reason) {
        markDeadInternal(deliveryId, claimedAttemptCount, truncateError(reason), clock.instant());
    }

    private void markDeadInternal(Long deliveryId, int claimedAttemptCount, String reason, Instant now) {
        final int updated = notificationDeliveryRepository.markDead(deliveryId, claimedAttemptCount, reason, now);

        if (updated == 0) {
            log.debug("Skipped stale DEAD transition for notification delivery: id={}, attempt={}", deliveryId, claimedAttemptCount);
        } else {
            log.warn("Marked notification delivery as DEAD: id={}, attempt={}, reason={}", deliveryId, claimedAttemptCount, reason);
        }
    }

    private Duration resolveRetryDelay(int attemptCount) {
        final List<Duration> delays = notificationDeliveryProperties.retryDelays();

        final int index = Math.clamp(attemptCount - 1, 0, delays.size() - 1);

        return delays.get(index);
    }

    private static String truncateError(String errorMessage) {
        if (errorMessage == null || errorMessage.isBlank()) {
            return "Unknown delivery error";
        }

        final String trimmed = errorMessage.trim();

        return trimmed.length() <= MAX_ERROR_LENGTH
                ? trimmed
                : trimmed.substring(0, MAX_ERROR_LENGTH);
    }
}
