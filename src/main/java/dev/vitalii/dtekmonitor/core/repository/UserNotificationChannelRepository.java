package dev.vitalii.dtekmonitor.core.repository;

import dev.vitalii.dtekmonitor.core.entity.UserNotificationChannel;
import dev.vitalii.dtekmonitor.core.model.NotificationChannelCode;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserNotificationChannelRepository extends JpaRepository<UserNotificationChannel, Long> {

    @EntityGraph(attributePaths = "channel")
    List<UserNotificationChannel> findAllByUserIdOrderByCreatedAtAsc(Long userId);

    @EntityGraph(attributePaths = "channel")
    Optional<UserNotificationChannel> findByIdAndUserId(Long id, Long userId);

    boolean existsByUserIdAndChannelIdAndDestinationKey(Long userId, Long channelId, String destinationKey);

    Optional<UserNotificationChannel> findByUserIdAndChannelCodeAndDestinationKey(
            Long userId,
            NotificationChannelCode code,
            String destinationKey
    );
}
