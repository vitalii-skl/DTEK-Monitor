package dev.vitalii.dtekscraper.core.entity;

import dev.vitalii.dtekscraper.web.dto.response.OutageScheduleResponse;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.Immutable;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.List;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Table(
        name = "schedule_snapshots",
        schema = "public",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_schedule_snapshots_published_at",
                        columnNames = {"published_at"}
                )
        }
)
@Immutable  // Append-only entity (Hibernate skips dirty checking on flush)
@Entity
public class ScheduleSnapshot {

    @Id
    @GeneratedValue(
            strategy = GenerationType.SEQUENCE,
            generator = "schedule_snapshots_id_gen"
    )
    @SequenceGenerator(
            name = "schedule_snapshots_id_gen",
            sequenceName = "schedule_snapshots_id_seq",
            allocationSize = 1,
            schema = "public"
    )
    private Long id;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "published_at", nullable = false, updatable = false)
    private Instant publishedAt;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "days", columnDefinition = "jsonb", nullable = false, updatable = false)
    private List<OutageScheduleResponse.DailyScheduleDto> days;


    public ScheduleSnapshot(
            Instant publishedAt,
            List<OutageScheduleResponse.DailyScheduleDto> days) {
        this.publishedAt = publishedAt;
        this.days = days != null ? List.copyOf(days) : List.of();
    }
}
