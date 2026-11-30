package dev.vitalii.dtekscraper.core.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.jspecify.annotations.NonNull;

import java.time.Instant;
import java.util.Locale;

@Getter
@Setter
@NoArgsConstructor
@Table(name = "users", schema = "public")
@Entity
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "users_id_gen")
    @SequenceGenerator(name = "users_id_gen", sequenceName = "users_id_seq", schema = "public", allocationSize = 1)
    private Long id;

    @Column(name = "email", nullable = false, updatable = false, length = 100)
    private String email;

    @Column(name = "name", length = 100)
    private String name;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "deactivated_at")
    private Instant deactivatedAt;


    public User(@NonNull String email, @NonNull Instant createdAt) {
        this.email = email.trim().toLowerCase(Locale.ROOT);
        this.createdAt = createdAt;
    }
}
