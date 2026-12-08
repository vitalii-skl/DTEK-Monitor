package dev.vitalii.dtekmonitor.core.repository;

import dev.vitalii.dtekmonitor.core.entity.Street;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StreetRepository extends JpaRepository<Street, Long> {

    @Query("""
            select s
            from Street s
            where s.deactivatedAt is null
            """)
    Page<Street> findAllActive(Pageable pageable);

    @Query("""
            select s
            from Street s
            where s.deactivatedAt is null
                and lower(s.name) like lower(concat('%', :query, '%') )
            """)
    Page<Street> findActive(@Param("query") String query, Pageable pageable);

    Optional<Street> findByIdAndDeactivatedAtIsNull(Long id);

    @Query("""
            select s
            from Street s
            where s.deactivatedAt is null
            and exists
                (
                    select 1
                    from UserAddress ua
                    join ua.user u
                    where ua.street = s
                        and ua.enabled = true
                        and u.deactivatedAt is null
                )
            """)
    List<Street> findMonitoredStreets();
}
