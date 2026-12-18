package dev.vitalii.dtekmonitor.core.service;

import dev.vitalii.dtekmonitor.core.entity.NotificationPayload;
import dev.vitalii.dtekmonitor.core.entity.NotificationSubscription;
import dev.vitalii.dtekmonitor.core.enums.PowerStatus;
import dev.vitalii.dtekmonitor.core.model.NotificationEventType;
import dev.vitalii.dtekmonitor.core.model.Schedule;
import dev.vitalii.dtekmonitor.core.repository.NotificationSubscriptionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Log4j2
@RequiredArgsConstructor
@Service
public class ScheduleNotificationService {

    private static final Duration NOTIFICATION_TTL = Duration.ofHours(6);

    private final ScheduleChangeDetector scheduleChangeDetector;
    private final ScheduleNotificationFormatter scheduleNotificationFormatter;
    private final NotificationSubscriptionRepository notificationSubscriptionRepository;
    private final NotificationDeliveryService notificationDeliveryService;
    private final Clock clock;


    @Transactional
    public void enqueueScheduleChanged(Schedule previous, Schedule incoming) {
        final Map<String, Set<LocalDate>> changedByGroup = scheduleChangeDetector
                .findChangedDatesByGroup(previous, incoming);

        if (changedByGroup.isEmpty()) {
            log.debug(
                    "No outage group schedule changes detected: publishedAt={}",
                    incoming.publishedAt()
            );
            return;
        }

        final String[] affectedGroups = changedByGroup.keySet().toArray(String[]::new);
        final List<Long> subscriptionIds = notificationSubscriptionRepository
                .findActiveIdsByAnyGroup(affectedGroups);

        if (subscriptionIds.isEmpty()) {
            return;
        }

        final List<NotificationSubscription> subscriptions = notificationSubscriptionRepository
                .findAllWithAddressByIdIn(subscriptionIds);
        final Map<String, Map<LocalDate, Map<String, PowerStatus>>> incomingByGroup =
                ScheduleChangeDetector.indexByGroup(incoming);

        final String dedupKey = incoming.publishedAt().toString();
        final Instant expiresAt = clock.instant().plus(NOTIFICATION_TTL);
        int enqueued = 0;

        for (NotificationSubscription subscription : subscriptions) {
            final NotificationPayload payload = scheduleNotificationFormatter.format(
                    subscription.getUserAddress(),
                    incoming.publishedAt(),
                    changedByGroup,
                    incomingByGroup
            );

            if (payload == null) {
                continue;
            }

            notificationDeliveryService.enqueue(
                    subscription.getId(),
                    NotificationEventType.SCHEDULE_CHANGED,
                    dedupKey,
                    payload,
                    expiresAt
            );

            enqueued++;
        }

        log.info(
                "Enqueued schedule change notifications: publishedAt={}, changedGroups={}, subscriptions={}",
                incoming.publishedAt(), changedByGroup.keySet(), enqueued
        );
    }
}
