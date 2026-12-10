package dev.vitalii.dtekmonitor.core.service;

import dev.vitalii.dtekmonitor.core.entity.NotificationChannel;
import dev.vitalii.dtekmonitor.core.entity.NotificationChannelConfig;
import dev.vitalii.dtekmonitor.core.entity.User;
import dev.vitalii.dtekmonitor.core.entity.UserNotificationChannel;
import dev.vitalii.dtekmonitor.core.exception.NotificationChannelUnavailableException;
import dev.vitalii.dtekmonitor.core.exception.UserNotFoundException;
import dev.vitalii.dtekmonitor.core.exception.UserNotificationChannelAlreadyExistsException;
import dev.vitalii.dtekmonitor.core.exception.UserNotificationChannelNotFoundException;
import dev.vitalii.dtekmonitor.core.repository.NotificationChannelRepository;
import dev.vitalii.dtekmonitor.core.repository.UserNotificationChannelRepository;
import dev.vitalii.dtekmonitor.core.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.List;

@RequiredArgsConstructor
@Service
public class UserNotificationChannelService {

    private final UserNotificationChannelRepository userNotificationChannelRepository;
    private final NotificationChannelRepository notificationChannelRepository;
    private final UserRepository userRepository;
    private final NotificationChannelConfigValidator channelConfigValidator;
    private final Clock clock;


    @Transactional(readOnly = true)
    public List<UserNotificationChannel> list(Long userId) {
        return userNotificationChannelRepository.findAllByUserIdOrderByCreatedAtAsc(userId);
    }

    @Transactional
    public UserNotificationChannel create(
            Long userId, NotificationChannelConfig config) {
        final User user = userRepository.findById(userId)
                .filter(u -> u.getDeactivatedAt() == null)
                .orElseThrow(() -> new UserNotFoundException(userId));

        final NotificationChannelConfig normalizedConfig = channelConfigValidator.validateAndNormalize(config);

        final NotificationChannel channel = notificationChannelRepository.findByCodeAndEnabledTrue(normalizedConfig.channelCode())
                .orElseThrow(() -> new NotificationChannelUnavailableException(normalizedConfig.channelCode()));

        final String destinationKey = normalizedConfig.destinationKey();

        if (userNotificationChannelRepository.existsByUserIdAndChannelIdAndDestinationKey(userId, channel.getId(), destinationKey)) {
            throw new UserNotificationChannelAlreadyExistsException(channel.getCode(), destinationKey);
        }

        final Instant now = clock.instant();

        final UserNotificationChannel entity = new UserNotificationChannel();
        entity.setUser(user);
        entity.setChannel(channel);
        entity.setDestinationKey(destinationKey);
        entity.setLabel(channel.getName());
        entity.setConfig(normalizedConfig);
        entity.setEnabled(true);
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);

        return userNotificationChannelRepository.save(entity);
    }

    @Transactional
    public void delete(Long userId, Long id) {
        final UserNotificationChannel entity = userNotificationChannelRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new UserNotificationChannelNotFoundException(id));

        userNotificationChannelRepository.delete(entity);
    }
}
