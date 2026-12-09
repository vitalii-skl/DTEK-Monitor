package dev.vitalii.dtekmonitor.core.entity;

import dev.vitalii.dtekmonitor.core.model.NotificationDeliveryStatus;
import dev.vitalii.dtekmonitor.core.model.NotificationEventType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@Table(name = "notification_deliveries", schema = "public")
@Entity
public class NotificationDelivery {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "notification_deliveries_id_gen")
    @SequenceGenerator(
            name = "notification_deliveries_id_gen",
            sequenceName = "notification_deliveries_id_seq",
            allocationSize = 1
    )
    private Long id;

    @JoinColumn(name = "subscription_id", nullable = false)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private NotificationSubscription subscription;

    @Enumerated(EnumType.STRING)
    @Column(name = "event_type", nullable = false, length = 32)
    private NotificationEventType eventType;

    @Column(name = "dedup_key", nullable = false, length = 128)
    private String dedupKey;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb", nullable = false)
    private NotificationPayload payload;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private NotificationDeliveryStatus status = NotificationDeliveryStatus.PENDING;

    @Column(name = "attempt_count", nullable = false)
    private int attemptCount;

    @Column(name = "next_retry_at", nullable = false)
    private Instant nextRetryAt;

    @Column(name = "expires_at")
    private Instant expiresAt;

    @Column(name = "last_error")
    private String lastError;

    @Column(name = "sent_at")
    private Instant sentAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

}
