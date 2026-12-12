package dev.vitalii.dtekmonitor.core.repository;

import dev.vitalii.dtekmonitor.core.entity.NotificationSubscription;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface NotificationSubscriptionRepository extends JpaRepository<NotificationSubscription, Long> {

    boolean existsByUserAddressIdAndUserNotificationChannelId(Long userAddressId, Long userNotificationChannelId);

    Optional<NotificationSubscription> findByIdAndUserAddressUserId(Long id, Long userId);

    List<NotificationSubscription> findAllByUserAddressUserIdOrderByCreatedAtAsc(Long userId);

    @EntityGraph(attributePaths = {
            "userAddress",
            "userAddress.user",
            "userNotificationChannel",
            "userNotificationChannel.channel"
    })
    List<NotificationSubscription> findAllWithChannelByIdIn(Collection<Long> ids);
}
