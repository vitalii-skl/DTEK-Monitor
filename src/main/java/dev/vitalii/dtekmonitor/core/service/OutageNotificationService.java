package dev.vitalii.dtekmonitor.core.service;

import dev.vitalii.dtekmonitor.core.entity.NotificationPayload;
import dev.vitalii.dtekmonitor.core.entity.NotificationSubscription;
import dev.vitalii.dtekmonitor.core.model.NotificationEventType;
import dev.vitalii.dtekmonitor.core.model.StreetActiveOutages;
import dev.vitalii.dtekmonitor.core.repository.NotificationSubscriptionRepository;
import dev.vitalii.dtekmonitor.core.service.OutageChangeDetector.OutageChange;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;

@Log4j2
@RequiredArgsConstructor
@Service
public class OutageNotificationService {

    private static final Duration NOTIFICATION_TTL = Duration.ofHours(2);

    private final OutageChangeDetector outageChangeDetector;
    private final OutageNotificationFormatter outageNotificationFormatter;
    private final NotificationSubscriptionRepository notificationSubscriptionRepository;
    private final NotificationDeliveryService notificationDeliveryService;
    private final Clock clock;


    @Transactional
    public void enqueueOutageChanges(Long streetId, StreetActiveOutages previous, StreetActiveOutages incoming) {
        final Map<String, OutageChange> changesByBuilding = outageChangeDetector
                .detectChanges(previous, incoming);

        if (changesByBuilding.isEmpty()) {
            log.debug("No active outage changes detected: streetId={}", streetId);
            return;
        }

        final List<Long> subscriptionIds = notificationSubscriptionRepository
                .findActiveIdsByStreetAndBuildings(streetId, changesByBuilding.keySet());

        if (subscriptionIds.isEmpty()) {
            return;
        }

        final List<NotificationSubscription> subscriptions = notificationSubscriptionRepository
                .findAllWithAddressByIdIn(subscriptionIds);

        final String dedupKey = incoming.reportedAt().toString();
        final Instant expiresAt = clock.instant().plus(NOTIFICATION_TTL);
        int enqueued = 0;

        for (NotificationSubscription subscription : subscriptions) {
            final OutageChange change = changesByBuilding.get(subscription.getUserAddress().getBuilding());

            if (change == null) {
                continue;
            }

            final NotificationPayload payload = outageNotificationFormatter
                    .format(subscription.getUserAddress(), change);

            notificationDeliveryService.enqueue(
                    subscription.getId(),
                    toEventType(change.kind()),
                    dedupKey,
                    payload,
                    expiresAt
            );

            enqueued++;
        }

        log.info(
                "Enqueued active outage notifications: reportedAt={}, streetId={}, changedBuildings={}, subscriptions={}",
                incoming.reportedAt(), streetId, changesByBuilding.keySet(), enqueued
        );
    }

    private static NotificationEventType toEventType(OutageChange.Kind kind) {
        return switch (kind) {
            case DETECTED, UPDATED -> NotificationEventType.OUTAGE_DETECTED;
            case CLEARED -> NotificationEventType.OUTAGE_CLEARED;
        };
    }
}
