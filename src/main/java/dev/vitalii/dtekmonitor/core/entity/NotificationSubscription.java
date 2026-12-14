package dev.vitalii.dtekmonitor.core.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@Table(name = "notification_subscriptions", schema = "public")
@Entity
public class NotificationSubscription {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "notification_subscriptions_id_gen")
    @SequenceGenerator(
            name = "notification_subscriptions_id_gen",
            sequenceName = "notification_subscriptions_id_seq",
            allocationSize = 1
    )
    private Long id;

    @JoinColumn(name = "user_address_id", nullable = false)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private UserAddress userAddress;

    @JoinColumn(name = "user_notification_channel_id", nullable = false)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private UserNotificationChannel userNotificationChannel;

    @Column(nullable = false)
    private boolean enabled = true;

    @Column
    private String label;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}
