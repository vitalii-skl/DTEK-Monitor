package dev.vitalii.dtekmonitor.core.repository;

import dev.vitalii.dtekmonitor.core.entity.UserAddress;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserAddressRepository extends JpaRepository<UserAddress, Long> {

    boolean existsByUserIdAndStreetIdAndBuilding(Long userId, Long streetId, String building);

    boolean existsByUserIdAndMainTrue(Long userId);

    Optional<UserAddress> findByIdAndUserId(Long id, Long userId);
}
