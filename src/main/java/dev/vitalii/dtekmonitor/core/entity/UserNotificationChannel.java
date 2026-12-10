package dev.vitalii.dtekmonitor.core.entity;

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
@Table(name = "user_notification_channels", schema = "public")
@Entity
public class UserNotificationChannel {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "user_notification_channels_id_gen")
    @SequenceGenerator(
            name = "user_notification_channels_id_gen",
            sequenceName = "user_notification_channels_id_seq",
            allocationSize = 1
    )
    private Long id;

    @JoinColumn(name = "user_id", nullable = false)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private User user;

    @JoinColumn(name = "channel_id", nullable = false)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private NotificationChannel channel;

    @Column(name = "destination_key", nullable = false, length = 255)
    private String destinationKey;

    @Column(length = 64)
    private String label;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb", nullable = false)
    private NotificationChannelConfig config;

    @Column(nullable = false)
    private boolean enabled = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}
