package dev.vitalii.dtekmonitor.core.repository;

import dev.vitalii.dtekmonitor.core.entity.NotificationSubscription;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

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

    @EntityGraph(attributePaths = {
            "userAddress",
            "userAddress.street"
    })
    List<NotificationSubscription> findAllWithAddressByIdIn(Collection<Long> ids);

    @Query(value = """
            select ns.id
            from public.notification_subscriptions ns
                join public.user_addresses ua on ua.id = ns.user_address_id
                join public.users u on u.id = ua.user_id
                join public.user_notification_channels unc on unc.id = ns.user_notification_channel_id
                join public.notification_channels nc on nc.id = unc.channel_id
            where ns.enabled = true
                and ua.enabled = true
                and u.deactivated_at is null
                and unc.enabled = true
                and nc.enabled = true
                and ua.groups && cast(:groups as text[])
            """, nativeQuery = true)
    List<Long> findActiveIdsByAnyGroup(@Param("groups") String[] groups);

    @Query("""
            select ns.id
            from NotificationSubscription ns
                join ns.userAddress ua
                join ua.user u
                join ns.userNotificationChannel unc
                join unc.channel nc
            where ns.enabled = true
                and ua.enabled = true
                and u.deactivatedAt is null
                and unc.enabled = true
                and nc.enabled = true
                and ua.street.id = :streetId
                and ua.building in :buildings
            """)
    List<Long> findActiveIdsByStreetAndBuildings(
            @Param("streetId") Long streetId,
            @Param("buildings") Collection<String> buildings
    );
}
