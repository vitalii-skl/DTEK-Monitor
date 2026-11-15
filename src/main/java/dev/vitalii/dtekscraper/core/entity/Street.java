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
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "street_id_seq")
    @SequenceGenerator(name = "street_id_gen", sequenceName = "street_id_seq")
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    @Column
    private Instant deactivatedAt = null;

    public boolean isActive() {
        return deactivatedAt == null;
    }
}
