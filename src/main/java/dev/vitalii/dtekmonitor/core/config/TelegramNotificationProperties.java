package dev.vitalii.dtekmonitor.core.config;

import org.jspecify.annotations.Nullable;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "dtek.notifications.telegram")
public record TelegramNotificationProperties(
        @Nullable String botToken,
        @Nullable String botUsername,
        String baseUrl,
        boolean pollingEnabled
) {
    private static final String DEFAULT_BASE_URL = "https://api.telegram.org";


    public TelegramNotificationProperties {
        botToken = (botToken == null || botToken.isBlank()) ? null : botToken.trim();
        botUsername = normalizeUsername(botUsername);
        baseUrl = normalizeBaseUrl(baseUrl);
    }

    @Nullable
    private static String normalizeUsername(@Nullable String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        final String trimmed = value.trim();

        final String normalized = trimmed.startsWith("@")
                ? trimmed.substring(1).trim()
                : trimmed;

        return normalized.isEmpty()
                ? null
                : normalized;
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
