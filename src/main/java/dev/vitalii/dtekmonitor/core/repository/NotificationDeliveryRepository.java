package dev.vitalii.dtekmonitor.core.repository;

import dev.vitalii.dtekmonitor.core.entity.NotificationDelivery;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationDeliveryRepository extends JpaRepository<NotificationDelivery, Long> {
}
