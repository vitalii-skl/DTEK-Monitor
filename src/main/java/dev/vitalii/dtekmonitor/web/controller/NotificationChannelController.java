package dev.vitalii.dtekmonitor.web.controller;

import dev.vitalii.dtekmonitor.core.service.NotificationChannelService;
import dev.vitalii.dtekmonitor.core.service.TelegramLinkService;
import dev.vitalii.dtekmonitor.security.Actor;
import dev.vitalii.dtekmonitor.web.dto.response.NotificationChannelResponse;
import dev.vitalii.dtekmonitor.web.dto.response.TelegramLinkResponse;
import dev.vitalii.dtekmonitor.web.mapper.NotificationChannelWebMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RequiredArgsConstructor
@RequestMapping("/api/v1/notification-channels")
@RestController
public class NotificationChannelController {

    private final NotificationChannelService notificationChannelService;
    private final NotificationChannelWebMapper notificationChannelWebMapper;
    private final TelegramLinkService telegramLinkService;


    @GetMapping
    public List<NotificationChannelResponse> list() {
        return notificationChannelWebMapper.toResponses(
                notificationChannelService.listEnabled()
        );
    }

    @PostMapping("/telegram/link")
    public TelegramLinkResponse createTelegramLink(@AuthenticationPrincipal Actor actor) {
        final TelegramLinkService.LinkResult result = telegramLinkService.createLink(actor.id());

        return new TelegramLinkResponse(result.url(), result.expiresAt());
    }
}
