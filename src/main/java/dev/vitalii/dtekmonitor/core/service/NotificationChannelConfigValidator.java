package dev.vitalii.dtekmonitor.core.service;

import dev.vitalii.dtekmonitor.core.entity.NotificationChannelConfig;
import dev.vitalii.dtekmonitor.core.exception.InvalidNotificationChannelConfigException;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.util.regex.Pattern;

@Component
public class NotificationChannelConfigValidator {

    private static final Pattern NTFY_TOPIC_PATH = Pattern.compile("^/[A-Za-z0-9_-]{1,64}$");
    private static final Pattern TELEGRAM_CHAT_ID = Pattern.compile("^-?\\d{5,20}$");


    public NotificationChannelConfig validateAndNormalize(NotificationChannelConfig config) {
        return switch (config) {
            case NotificationChannelConfig.Ntfy ntfy -> validateNtfy(ntfy);
            case NotificationChannelConfig.Telegram telegram -> validateTelegram(telegram);
        };
    }

    private NotificationChannelConfig validateNtfy(NotificationChannelConfig.Ntfy ntfy) {
        if (ntfy.topicUrl() == null) {
            throw new InvalidNotificationChannelConfigException("ntfy topicUrl must not be blank");
        }

        final URI uri = createUri(ntfy.topicUrl());

        if (!"https".equalsIgnoreCase(uri.getScheme()) || !"ntfy.sh".equalsIgnoreCase(uri.getHost())) {
            throw new InvalidNotificationChannelConfigException("ntfy topicUrl must use https://ntfy.sh");
        }

        if (uri.getPort() != -1
                || uri.getRawUserInfo() != null
                || uri.getRawQuery() != null
                || uri.getRawFragment() != null) {
            throw new InvalidNotificationChannelConfigException("ntfy topicUrl must not contain port, credentials, query, or fragment");
        }

        final String rawPath = uri.getRawPath();

        if (rawPath == null || !NTFY_TOPIC_PATH.matcher(rawPath).matches()) {
            throw new InvalidNotificationChannelConfigException("ntfy topicUrl must include a valid topic name (1-64 chars: letters, digits, '_', '-')");
        }

        final String normalizedUrl = "https://ntfy.sh" + rawPath;

        return new NotificationChannelConfig.Ntfy(normalizedUrl, ntfy.token());
    }

    private URI createUri(String url) {
        try {
            return URI.create(url);
        } catch (IllegalArgumentException e) {
            throw new InvalidNotificationChannelConfigException("Invalid ntfy topicUrl");
        }
    }

    private NotificationChannelConfig validateTelegram(NotificationChannelConfig.Telegram telegram) {
        if (telegram.chatId() == null
                || !TELEGRAM_CHAT_ID.matcher(telegram.chatId()).matches()) {
            throw new InvalidNotificationChannelConfigException("Telegram chatId must be a valid numeric ID");
        }
        return telegram;
    }
}
