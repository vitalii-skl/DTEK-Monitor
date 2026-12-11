package dev.vitalii.dtekmonitor.core.repository;

import dev.vitalii.dtekmonitor.core.entity.NotificationSubscription;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface NotificationSubscriptionRepository extends JpaRepository<NotificationSubscription, Long> {

    boolean existsByUserAddressIdAndUserNotificationChannelId(Long userAddressId, Long userNotificationChannelId);

    Optional<NotificationSubscription> findByIdAndUserAddressUserId(Long id, Long userId);

    List<NotificationSubscription> findAllByUserAddressUserIdOrderByCreatedAtAsc(Long userId);
}
