package dev.vitalii.dtekmonitor.core.service;

import dev.vitalii.dtekmonitor.core.entity.NotificationPayload;
import dev.vitalii.dtekmonitor.core.entity.NotificationSubscription;
import dev.vitalii.dtekmonitor.core.entity.UserAddress;
import dev.vitalii.dtekmonitor.core.model.NotificationEventType;
import dev.vitalii.dtekmonitor.core.model.Schedule;
import dev.vitalii.dtekmonitor.core.repository.NotificationSubscriptionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Log4j2
@RequiredArgsConstructor
@Service
public class ScheduleNotificationService {

    private static final int DEFAULT_PRIORITY = 3;
    private static final Duration NOTIFICATION_TTL = Duration.ofHours(6);

    private final ScheduleChangeDetector scheduleChangeDetector;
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

        final String dedupKey = incoming.publishedAt().toString();
        final Instant expiresAt = clock.instant().plus(NOTIFICATION_TTL);
        int enqueued = 0;

        for (NotificationSubscription subscription : subscriptions) {
            final NotificationPayload payload = buildPayload(subscription.getUserAddress(), changedByGroup);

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

    @Nullable
    private static NotificationPayload buildPayload(UserAddress address, Map<String, Set<LocalDate>> changedByGroup) {
        final List<String> matchedGroups = new ArrayList<>();
        final Set<LocalDate> matchedDates = new TreeSet<>();

        for (final String group : address.getGroups()) {
            final Set<LocalDate> dates = changedByGroup.get(group);

            if (dates != null && !dates.isEmpty()) {
                matchedGroups.add(group);
                matchedDates.addAll(dates);
            }
        }

        if (matchedGroups.isEmpty()) {
            return null;
        }

        final String addressTitle = formatAddress(address);
        final String groupText = String.join(", ", matchedGroups);
        final String datesText = matchedDates.stream()
                .map(LocalDate::toString)
                .collect(Collectors.joining(", "));

        final String title = "Schedule updated: " + addressTitle;
        final String body = "Outage schedule changed for group(s) " + groupText + " on " + datesText + ".";

        return new NotificationPayload(title, body, DEFAULT_PRIORITY);
    }

    private static String formatAddress(UserAddress address) {
        final String streetLine = address.getStreet().getName() + ", " + address.getBuilding();

        if (address.getLabel() != null && !address.getLabel().isBlank()) {
            return address.getLabel() + " (" + streetLine + ")";
        }

        return streetLine;
    }
}
