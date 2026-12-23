package dev.vitalii.dtekmonitor.core.repository;

import dev.vitalii.dtekmonitor.core.entity.NotificationChannel;
import dev.vitalii.dtekmonitor.core.model.NotificationChannelCode;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface NotificationChannelRepository extends JpaRepository<NotificationChannel, Long> {

    List<NotificationChannel> findAllByEnabledTrueOrderByIdAsc();

    Optional<NotificationChannel> findByCodeAndEnabledTrue(NotificationChannelCode code);

    Optional<NotificationChannel> findByCode(NotificationChannelCode code);
}
