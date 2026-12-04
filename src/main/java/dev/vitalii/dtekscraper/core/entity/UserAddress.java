package dev.vitalii.dtekscraper.core.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EntityListeners(
        AuditingEntityListener.class
)
@Table(
        name = "user_addresses",
        schema = "public"
)
@Entity
public class UserAddress {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "user_addresses_gen")
    @SequenceGenerator(name = "user_addresses_gen", sequenceName = "user_addresses_id_seq", allocationSize = 1)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, updatable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "street_id", nullable = false, updatable = false)
    private Street street;

    @Column(name = "building", nullable = false, length = 32, updatable = false)
    private String building;

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(name = "groups", columnDefinition = "text[]", nullable = false)
    private List<String> groups = new ArrayList<>();

    @Column(name = "label", length = 64)
    private String label;

    @Column(name = "enabled", nullable = false)
    private boolean enabled;

    @Column(name = "main", nullable = false)
    private boolean main;

    @Column(name = "groups_synced_at", nullable = false)
    private Instant groupsSyncedAt;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;


    public UserAddress(
            User user,
            Street street,
            String building,
            Collection<String> groups,
            String label,
            boolean main,
            Instant now) {
        this.user = user;
        this.street = street;
        this.building = building;
        this.groups = normalizeGroups(groups);
        this.label = label;
        this.main = main;
        this.enabled = true;
        this.groupsSyncedAt = now;
    }

    public void updateLabel(String label) {
        this.label = label;
    }

    public void enable() {
        this.enabled = true;
    }

    public void disable() {
        this.enabled = false;
    }

    public void updateGroups(Collection<String> groups, Instant now) {
        this.groups = normalizeGroups(groups);
        this.groupsSyncedAt = now;
    }

    public void setMain() {
        this.main = true;
    }

    public void unsetMain() {
        this.main = false;
    }

    private static List<String> normalizeGroups(Collection<String> groups) {
        return new ArrayList<>(new LinkedHashSet<>(groups));
    }
}
