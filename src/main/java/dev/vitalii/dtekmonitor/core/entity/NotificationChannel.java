package dev.vitalii.dtekmonitor.core.entity;

import dev.vitalii.dtekmonitor.core.model.NotificationChannelCode;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Table(name = "notification_channels", schema = "public")
@Entity
public class NotificationChannel {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "notification_channels_id_gen")
    @SequenceGenerator(
            name = "notification_channels_id_gen",
            sequenceName = "notification_channels_id_seq",
            allocationSize = 1
    )
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, unique = true, length = 32)
    private NotificationChannelCode code;

    @Column(nullable = false, length = 64)
    private String name;

    @Column(nullable = false)
    private boolean enabled = true;
}
