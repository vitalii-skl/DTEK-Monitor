package dev.vitalii.dtekmonitor.core.config;

import org.jspecify.annotations.Nullable;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "dtek.notifications.telegram")
public record TelegramNotificationProperties(
        @Nullable String botToken,
        String baseUrl
) {
    private static final String DEFAULT_BASE_URL = "https://api.telegram.org";


    public TelegramNotificationProperties {
        botToken = (botToken == null || botToken.isBlank()) ? null : botToken.trim();
        baseUrl = normalizeBaseUrl(baseUrl);
    }

    private static String normalizeBaseUrl(@Nullable String value) {
        if (value == null) {
            return DEFAULT_BASE_URL;
        }

        final String trimmed = value.trim();
        int end = trimmed.length();

        while (end > 0 && trimmed.charAt(end - 1) == '/') {
            end--;
        }

        return end == 0
                ? DEFAULT_BASE_URL
                : trimmed.substring(0, end);
    }
}
