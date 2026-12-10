package dev.vitalii.dtekmonitor.web.controller;

import dev.vitalii.dtekmonitor.core.service.UserNotificationChannelService;
import dev.vitalii.dtekmonitor.security.Actor;
import dev.vitalii.dtekmonitor.web.dto.request.CreateUserNotificationChannelRequest;
import dev.vitalii.dtekmonitor.web.dto.response.UserNotificationChannelResponse;
import dev.vitalii.dtekmonitor.web.mapper.UserNotificationChannelWebMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequiredArgsConstructor
@RequestMapping("/api/v1/user-notification-channels")
@RestController
public class UserNotificationChannelController {

    private final UserNotificationChannelService userNotificationChannelService;
    private final UserNotificationChannelWebMapper userNotificationChannelWebMapper;


    @GetMapping
    public List<UserNotificationChannelResponse> list(
            @AuthenticationPrincipal Actor actor) {
        return userNotificationChannelWebMapper.toResponses(
                userNotificationChannelService.list(actor.id())
        );
    }

    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping
    public UserNotificationChannelResponse create(
            @AuthenticationPrincipal Actor actor,
            @Valid @RequestBody CreateUserNotificationChannelRequest request) {
        return userNotificationChannelWebMapper.toResponse(
                userNotificationChannelService.create(actor.id(), request.config())
        );
    }

    @ResponseStatus(HttpStatus.NO_CONTENT)
    @DeleteMapping("/{id}")
    public void delete(
            @AuthenticationPrincipal Actor actor,
            @PathVariable Long id) {
        userNotificationChannelService.delete(actor.id(), id);
    }
}
