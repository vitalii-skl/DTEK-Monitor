package dev.vitalii.dtekmonitor.core.service;

import dev.vitalii.dtekmonitor.core.entity.NotificationChannel;
import dev.vitalii.dtekmonitor.core.repository.NotificationChannelRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@RequiredArgsConstructor
@Service
public class NotificationChannelService {

    private final NotificationChannelRepository notificationChannelRepository;


    @Transactional(readOnly = true)
    public List<NotificationChannel> listEnabled() {
        return notificationChannelRepository.findAllByEnabledTrueOrderByIdAsc();
    }
}
