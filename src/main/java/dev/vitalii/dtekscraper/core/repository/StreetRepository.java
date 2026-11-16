package dev.vitalii.dtekscraper.core.repository;

import dev.vitalii.dtekscraper.core.entity.Street;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface StreetRepository extends JpaRepository<Street, Long> {

    @Query("""
            select s.name
            from Street s
            where s.deactivatedAt is null
            order by s.name
            """)
    Page<String> findActiveStreetNames(Pageable pageable);

    @Query("""
            select s.name
            from Street s
            where s.deactivatedAt is null
                and lower(s.name) like lower(concat('%', :query, '%') )
            order by s.name
            """)
    Page<String> findActiveStreetNames(@Param("query") String query, Pageable pageable);
}
