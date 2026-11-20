package dev.vitalii.dtekscraper.core.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Table(
        name = "streets",
        schema = "public",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_streets_name",
                        columnNames = {"name"}
                )
        }
)
@Entity
public class Street {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "streets_id_gen")
    @SequenceGenerator(name = "streets_id_gen", sequenceName = "streets_id_seq", schema = "public")
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(name = "deactivated_at")
    private Instant deactivatedAt = null;

    public boolean isActive() {
        return deactivatedAt == null;
    }
}
