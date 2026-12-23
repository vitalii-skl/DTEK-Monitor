package dev.vitalii.dtekmonitor.integration.notification;

import dev.vitalii.dtekmonitor.core.entity.NotificationChannelConfig;
import dev.vitalii.dtekmonitor.core.entity.NotificationPayload;
import dev.vitalii.dtekmonitor.core.service.NotificationMessages;
import dev.vitalii.dtekmonitor.core.service.NotificationMessages.Key;
import dev.vitalii.dtekmonitor.core.service.TelegramLinkService;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Component
public class TelegramUpdateHandler {

    private static final int DEFAULT_PRIORITY = 3;

    private final TelegramLinkService linkService;
    private final TelegramNotificationSender sender;
    private final NotificationMessages messages;


    public void handle(long chatId, @Nullable String text) {
        if (text == null || !text.startsWith("/start")) {
            return;
        }

        final String trimmed = text.trim();
        final String chatIdStr = String.valueOf(chatId);

        if (trimmed.equals("/start")) {
            reply(chatIdStr, Key.TELEGRAM_START_USAGE);
            return;
        }

        if (!trimmed.startsWith("/start ")) {
            return;
        }

        final String token = trimmed.substring("/start ".length()).trim();
        final boolean linked = linkService.completeLink(token, chatIdStr);

        reply(
                chatIdStr,
                linked ? Key.TELEGRAM_LINK_SUCCESS : Key.TELEGRAM_LINK_INVALID
        );
    }

    private void reply(String chatId, Key messageKey) {
        final String body = messages.render(messageKey, messages.defaultLocale());

        sender.send(
                new NotificationChannelConfig.Telegram(chatId),
                new NotificationPayload("", body, DEFAULT_PRIORITY, null)
        );
    }
}
