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
import java.util.*;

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
        final Map<String, Map<LocalDate, NotificationEventType>> changedByGroup = scheduleChangeDetector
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

        final Instant expiresAt = clock.instant().plus(NOTIFICATION_TTL);
        int enqueued = 0;

        for (NotificationSubscription subscription : subscriptions) {
            final Map<LocalDate, Map<String, NotificationEventType>> changesByDate = groupChangesByDate(subscription.getUserAddress().getGroups(), changedByGroup);

            for (Map.Entry<LocalDate, Map<String, NotificationEventType>> dateEntry : changesByDate.entrySet()) {
                final LocalDate date = dateEntry.getKey();
                final Map<String, NotificationEventType> groupChanges = dateEntry.getValue();
                final NotificationEventType eventType = resolveEventType(groupChanges);

                final Map<String, Set<LocalDate>> singleDateByGroup = new LinkedHashMap<>();
                for (String group : groupChanges.keySet()) {
                    singleDateByGroup.put(group, Set.of(date));
                }

                final NotificationPayload payload = scheduleNotificationFormatter.format(
                        subscription.getUserAddress(),
                        incoming.publishedAt(),
                        eventType,
                        singleDateByGroup,
                        incomingByGroup
                );

                if (payload == null) {
                    continue;
                }

                final String dedupKey = incoming.publishedAt() + ":" + date;

                notificationDeliveryService.enqueue(
                        subscription.getId(),
                        eventType,
                        dedupKey,
                        payload,
                        expiresAt
                );

                enqueued++;
            }
        }

        log.info(
                "Enqueued schedule notifications: publishedAt={}, changedGroups={}, subscriptions={}, notifications={}",
                incoming.publishedAt(), changedByGroup.keySet(), subscriptions.size(), enqueued
        );
    }

    private static Map<LocalDate, Map<String, NotificationEventType>> groupChangesByDate(
            Iterable<String> addressGroups,
            Map<String, Map<LocalDate, NotificationEventType>> changesByGroup) {
        final Map<LocalDate, Map<String, NotificationEventType>> changesByDate = new TreeMap<>();

        for (String group : addressGroups) {
            final Map<LocalDate, NotificationEventType> dayChanges = changesByGroup.get(group);
            if (dayChanges == null || dayChanges.isEmpty()) {
                continue;
            }

            for (Map.Entry<LocalDate, NotificationEventType> dayEntry : dayChanges.entrySet()) {
                changesByDate
                        .computeIfAbsent(dayEntry.getKey(), ignored -> new LinkedHashMap<>())
                        .put(group, dayEntry.getValue());
            }
        }

        return changesByDate;
    }

    private static NotificationEventType resolveEventType(Map<String, NotificationEventType> groupChanges) {
        return groupChanges.containsValue(NotificationEventType.SCHEDULE_CHANGED)
                ? NotificationEventType.SCHEDULE_CHANGED
                : NotificationEventType.SCHEDULE_PUBLISHED;
    }
}
