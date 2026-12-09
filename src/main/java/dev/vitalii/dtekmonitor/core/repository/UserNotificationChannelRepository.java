package dev.vitalii.dtekmonitor.core.repository;

import dev.vitalii.dtekmonitor.core.entity.UserNotificationChannel;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserNotificationChannelRepository extends JpaRepository<UserNotificationChannel, Long> {
}
