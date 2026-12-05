package dev.vitalii.dtekscraper.core.repository;

import dev.vitalii.dtekscraper.core.entity.UserAddress;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserAddressRepository extends JpaRepository<UserAddress, Long> {

    boolean existsByUserIdAndStreetIdAndBuilding(Long userId, Long streetId, String building);

    boolean existsByUserIdAndMainTrue(Long userId);
}
