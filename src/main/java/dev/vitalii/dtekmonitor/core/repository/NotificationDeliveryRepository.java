package dev.vitalii.dtekmonitor.core.repository;

import dev.vitalii.dtekmonitor.core.entity.NotificationDelivery;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

public interface NotificationDeliveryRepository extends JpaRepository<NotificationDelivery, Long> {

    @Modifying
    @Query(
            value = """
                    insert into public.notification_deliveries(
                            subscription_id,
                            event_type,
                            dedup_key,
                            payload,
                            status,
                            attempt_count,
                            next_retry_at,
                            expires_at,
                            created_at,
                            updated_at)
                    values (:subscriptionId,
                            :eventType,
                            :dedupKey,
                            cast(:payloadJson as jsonb),
                            'PENDING',
                            0,
                            :now,
                            :expiresAt,
                            :now,
                            :now)
                    on conflict (subscription_id, event_type, dedup_key) do nothing
                    """,
            nativeQuery = true)
    int insertIgnore(
            @Param("subscriptionId") Long subscriptionId,
            @Param("eventType") String eventType,
            @Param("dedupKey") String dedupKey,
            @Param("payloadJson") String payloadJson,
            @Param("expiresAt") Instant expiresAt,
            @Param("now") Instant now
    );

    @Modifying
    @Query(
            value = """
                    update public.notification_deliveries
                    set status = 'EXPIRED',
                        updated_at = :now
                    where status in ('PENDING', 'FAILED')
                        and expires_at is not null
                        and expires_at <= :now
                    """,
            nativeQuery = true)
    int expireOverdue(@Param("now") Instant now);

    @Modifying
    @Query(
            value = """
                    update public.notification_deliveries
                    set status = 'DEAD',
                        last_error = coalesce(last_error, 'Delivery lease expired after maximum attempts'),
                        updated_at = :now
                    where status in ('PENDING', 'FAILED')
                      and next_retry_at <= :now
                      and attempt_count >= :maxAttempts
                    """,
            nativeQuery = true
    )
    int markExhaustedLeasesDead(@Param("now") Instant now, @Param("maxAttempts") int maxAttempts);

    @Query(
            value = """
                    update public.notification_deliveries
                    set attempt_count = attempt_count + 1,
                        next_retry_at = :leaseUntil,
                        updated_at = :now
                    where id in (
                        select id
                        from public.notification_deliveries
                        where status in ('PENDING', 'FAILED')
                            and next_retry_at <= :now
                            and attempt_count < :maxAttempts
                            and (expires_at is null or expires_at > :now)
                        order by next_retry_at, id
                        limit :batchSize
                        for update skip locked
                    )
                    returning *
                    """,
            nativeQuery = true
    )
    List<NotificationDelivery> claimDueBatch(
            @Param("now") Instant now,
            @Param("leaseUntil") Instant leaseUntil,
            @Param("maxAttempts") int maxAttempts,
            @Param("batchSize") int batchSize
    );

    @Modifying
    @Query(
            value = """
                    update public.notification_deliveries
                    set status = 'SENT',
                        sent_at = :now,
                        last_error = null,
                        updated_at = :now
                    where id = :id
                        and status in ('PENDING', 'FAILED')
                    """, nativeQuery = true
    )
    int markSent(@Param("id") Long id, @Param("now") Instant now);

    @Modifying
    @Query(value = """
            update public.notification_deliveries
            set status = 'FAILED',
                next_retry_at = :nextRetryAt,
                last_error = :lastError,
                updated_at = :now
            where id = :id
                and status in ('PENDING', 'FAILED')
                and attempt_count = :claimedAttemptCount
            """, nativeQuery = true)
    int markFailed(
            @Param("id") Long id,
            @Param("claimedAttemptCount") int claimedAttemptCount,
            @Param("nextRetryAt") Instant nextRetryAt,
            @Param("lastError") String lastError,
            @Param("now") Instant now
    );

    @Modifying
    @Query(value = """
            update public.notification_deliveries
            set status = 'DEAD',
                last_error = :lastError,
                updated_at = :now
            where id = :id
                and status in ('PENDING', 'FAILED')
                and attempt_count = :claimedAttemptCount
            """, nativeQuery = true)
    int markDead(
            @Param("id") Long id,
            @Param("claimedAttemptCount") int claimedAttemptCount,
            @Param("lastError") String lastError,
            @Param("now") Instant now
    );
}
