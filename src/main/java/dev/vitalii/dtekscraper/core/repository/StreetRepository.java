package dev.vitalii.dtekscraper.core.repository;

import dev.vitalii.dtekscraper.core.entity.Street;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StreetRepository extends JpaRepository<Street, Long> {
}
