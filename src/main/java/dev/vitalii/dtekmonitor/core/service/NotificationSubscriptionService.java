package dev.vitalii.dtekmonitor.core.service;

import dev.vitalii.dtekmonitor.core.entity.NotificationSubscription;
import dev.vitalii.dtekmonitor.core.entity.UserAddress;
import dev.vitalii.dtekmonitor.core.entity.UserNotificationChannel;
import dev.vitalii.dtekmonitor.core.exception.*;
import dev.vitalii.dtekmonitor.core.repository.NotificationSubscriptionRepository;
import dev.vitalii.dtekmonitor.core.repository.UserAddressRepository;
import dev.vitalii.dtekmonitor.core.repository.UserNotificationChannelRepository;
import dev.vitalii.dtekmonitor.core.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.Clock;
import java.time.Instant;
import java.util.List;

@RequiredArgsConstructor
@Service
public class NotificationSubscriptionService {

    private final NotificationSubscriptionRepository notificationSubscriptionRepository;
    private final UserAddressRepository userAddressRepository;
    private final UserNotificationChannelRepository userNotificationChannelRepository;
    private final UserRepository userRepository;
    private final Clock clock;


    @Transactional(readOnly = true)
    public List<NotificationSubscription> list(Long userId) {
        return notificationSubscriptionRepository.findAllByUserAddressUserIdOrderByCreatedAtAsc(userId);
    }

    @Transactional
    public NotificationSubscription create(Long userId, Long userAddressId, Long userNotificationChannelId, String label) {
        userRepository.findById(userId)
                .filter(u -> u.getDeactivatedAt() == null)
                .orElseThrow(() -> new UserNotFoundException(userId));

        final UserAddress userAddress = userAddressRepository.findByIdAndUserId(userAddressId, userId)
                .orElseThrow(() -> new UserAddressNotFoundException(userAddressId));

        final UserNotificationChannel userNotificationChannel = userNotificationChannelRepository
                .findByIdAndUserId(userNotificationChannelId, userId)
                .orElseThrow(() -> new UserNotificationChannelNotFoundException(userNotificationChannelId));

        if (notificationSubscriptionRepository.existsByUserAddressIdAndUserNotificationChannelId(userAddress.getId(), userNotificationChannel.getId())) {
            throw new NotificationSubscriptionAlreadyExistsException(userAddress.getId(), userNotificationChannel.getId());
        }

        final Instant now = clock.instant();

        final NotificationSubscription entity = new NotificationSubscription();
        entity.setUserAddress(userAddress);
        entity.setUserNotificationChannel(userNotificationChannel);
        entity.setEnabled(true);
        entity.setLabel(StringUtils.hasText(label) ? label.strip() : null);
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);

        return notificationSubscriptionRepository.save(entity);
    }

    @Transactional
    public void delete(Long userId, Long id) {
        final NotificationSubscription entity = notificationSubscriptionRepository
                .findByIdAndUserAddressUserId(id, userId)
                .orElseThrow(() -> new NotificationSubscriptionNotFoundException(id));

        notificationSubscriptionRepository.delete(entity);
    }
}
