package dev.vitalii.dtekmonitor.web.controller;

import dev.vitalii.dtekmonitor.core.service.NotificationSubscriptionService;
import dev.vitalii.dtekmonitor.security.Actor;
import dev.vitalii.dtekmonitor.web.dto.request.CreateNotificationSubscriptionRequest;
import dev.vitalii.dtekmonitor.web.dto.response.NotificationSubscriptionResponse;
import dev.vitalii.dtekmonitor.web.mapper.NotificationSubscriptionWebMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequiredArgsConstructor
@RequestMapping("/api/v1/notification-subscriptions")
@RestController
public class NotificationSubscriptionController {

    private final NotificationSubscriptionService notificationSubscriptionService;
    private final NotificationSubscriptionWebMapper notificationSubscriptionWebMapper;


    @GetMapping
    public List<NotificationSubscriptionResponse> list(@AuthenticationPrincipal Actor actor) {
        return notificationSubscriptionWebMapper.toResponses(
                notificationSubscriptionService.list(actor.id())
        );
    }

    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping
    public NotificationSubscriptionResponse create(
            @AuthenticationPrincipal Actor actor,
            @Valid @RequestBody CreateNotificationSubscriptionRequest request) {
        return notificationSubscriptionWebMapper.toResponse(
                notificationSubscriptionService.create(
                        actor.id(),
                        request.userAddressId(),
                        request.userNotificationChannelId(),
                        request.label()
                )
        );
    }

    @ResponseStatus(HttpStatus.NO_CONTENT)
    @DeleteMapping("/{id}")
    public void delete(
            @AuthenticationPrincipal Actor actor,
            @PathVariable Long id) {
        notificationSubscriptionService.delete(actor.id(), id);
    }
}
