package dev.vitalii.dtekmonitor.core.job;

import dev.vitalii.dtekmonitor.core.entity.*;
import dev.vitalii.dtekmonitor.core.repository.NotificationSubscriptionRepository;
import dev.vitalii.dtekmonitor.core.service.NotificationDeliveryService;
import dev.vitalii.dtekmonitor.integration.notification.NotificationSendException;
import dev.vitalii.dtekmonitor.integration.notification.NtfyNotificationSender;
import dev.vitalii.dtekmonitor.integration.notification.TelegramNotificationSender;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.jspecify.annotations.Nullable;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Log4j2
@RequiredArgsConstructor
@ConditionalOnProperty(
        name = "dtek.notifications.delivery.enabled",
        havingValue = "true",
        matchIfMissing = true
)
@Component
public class NotificationDeliveryWorker {

    private final NotificationDeliveryService notificationDeliveryService;
    private final NotificationSubscriptionRepository notificationSubscriptionRepository;
    private final NtfyNotificationSender ntfyNotificationSender;
    private final TelegramNotificationSender telegramNotificationSender;
    private final Clock clock;


    @Scheduled(fixedDelayString = "${dtek.notifications.delivery.fixed-delay:10s}")
    public void processDueDeliveries() {
        final List<NotificationDelivery> claimed = notificationDeliveryService.claimDueBatch();

        if (claimed.isEmpty()) {
            return;
        }

        final Set<Long> subscriptionIds = claimed.stream()
                .map(delivery -> delivery.getSubscription().getId())
                .collect(Collectors.toSet());

        final Map<Long, NotificationSubscription> subscriptionsById = notificationSubscriptionRepository
                .findAllWithChannelByIdIn(subscriptionIds)
                .stream()
                .collect(Collectors.toMap(NotificationSubscription::getId, Function.identity()));

        for (NotificationDelivery delivery : claimed) {
            try {
                processSingle(delivery, subscriptionsById);
            } catch (Exception e) {
                log.error("Failed to finalize notification delivery: id={}", delivery.getId(), e);
            }
        }
    }

    private void processSingle(
            NotificationDelivery delivery,
            Map<Long, NotificationSubscription> subscriptionsById) {
        if (delivery.getExpiresAt() != null && !delivery.getExpiresAt().isAfter(clock.instant())) {
            log.debug("Skipping expired claimed notification delivery: id={}", delivery.getId());
            return;
        }

        final NotificationSubscription subscription = subscriptionsById.get(delivery.getSubscription().getId());
        final String inactiveReason = findInactiveReason(subscription);

        if (inactiveReason != null) {
            notificationDeliveryService.markDead(delivery.getId(), delivery.getAttemptCount(), inactiveReason);
            return;
        }

        try {
            send(subscription.getUserNotificationChannel(), delivery.getPayload());
        } catch (NotificationSendException e) {
            notificationDeliveryService.recordFailure(delivery.getId(), delivery.getAttemptCount(), e.isRetryable(), e.getMessage());
            return;
        } catch (Exception e) {
            log.error("Unexpected error while sending notification delivery: id={}", delivery.getId(), e);
            notificationDeliveryService.recordFailure(delivery.getId(), delivery.getAttemptCount(), true, e.getMessage());
            return;
        }

        notificationDeliveryService.markSent(delivery.getId());
    }

    private void send(UserNotificationChannel channel, NotificationPayload payload) {
        switch (channel.getConfig()) {
            case NotificationChannelConfig.Ntfy ntfy -> ntfyNotificationSender.send(ntfy, payload);
            case NotificationChannelConfig.Telegram telegram -> telegramNotificationSender.send(telegram, payload);
        }
    }

    @Nullable
    private static String findInactiveReason(@Nullable NotificationSubscription subscription) {
        if (subscription == null) {
            return "Subscription no longer exists";
        }

        if (!subscription.isEnabled()) {
            return "Subscription is disabled";
        }

        if (!subscription.getUserAddress().isEnabled()) {
            return "User address is disabled";
        }

        if (subscription.getUserAddress().getUser().getDeactivatedAt() != null) {
            return "User account is deactivated";
        }

        if (!subscription.getUserNotificationChannel().isEnabled()) {
            return "User notification channel is disabled";
        }

        if (!subscription.getUserNotificationChannel().getChannel().isEnabled()) {
            return "Notification channel is disabled";
        }

        return null;
    }
}
