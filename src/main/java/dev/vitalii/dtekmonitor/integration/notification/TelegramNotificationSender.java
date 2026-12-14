package dev.vitalii.dtekmonitor.integration.notification;

import com.fasterxml.jackson.annotation.JsonProperty;
import dev.vitalii.dtekmonitor.core.config.TelegramNotificationProperties;
import dev.vitalii.dtekmonitor.core.entity.NotificationChannelConfig;
import dev.vitalii.dtekmonitor.core.entity.NotificationPayload;
import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.net.URI;

@Component
public class TelegramNotificationSender {

    private static final String PARSE_MODE_HTML = "HTML";
    private static final LinkPreviewOptions DISABLED_LINK_PREVIEW = new LinkPreviewOptions(true);

    private final RestClient restClient;
    private final TelegramNotificationProperties properties;


    public TelegramNotificationSender(
            @Qualifier("telegramRestClient") RestClient restClient,
            TelegramNotificationProperties properties) {
        this.restClient = restClient;
        this.properties = properties;
    }

    public void send(NotificationChannelConfig.Telegram config, NotificationPayload payload) {
        final String botToken = properties.botToken();

        if (botToken == null) {
            throw new NotificationSendException(false, "Telegram bot token is not configured");
        }

        if (config.chatId() == null) {
            throw new NotificationSendException(false, "Telegram chatId is blank");
        }

        final SendMessageRequest request = new SendMessageRequest(
                config.chatId(),
                formatMessage(payload),
                PARSE_MODE_HTML,
                payload.priority() <= 2,
                DISABLED_LINK_PREVIEW
        );

        final URI uri = URI.create(properties.baseUrl() + "/bot" + botToken + "/sendMessage");

        try {
            final TelegramResponse response = restClient.post()
                    .uri(uri)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request)
                    .retrieve()
                    .body(TelegramResponse.class);

            if (response == null) {
                throw new NotificationSendException(true, "Telegram returned an empty response body");
            }

            if (!response.ok()) {
                final String detail = redactToken(formatApiError(response), botToken);
                throw new NotificationSendException(false, "Telegram API rejected message: " + detail);
            }
        } catch (HttpStatusCodeException e) {
            final HttpStatusCode status = e.getStatusCode();
            final String detail = extractErrorDetail(e, botToken);
            throw new NotificationSendException(isRetryable(status), "Telegram returned HTTP " + status.value() + ": " + detail);
        } catch (RestClientException e) {
            final String detail = redactToken(e.getMessage(), botToken);
            throw new NotificationSendException(true, "Telegram request failed (" + e.getClass().getSimpleName() + "): " + detail);
        }
    }

    private static String formatMessage(NotificationPayload payload) {
        final String title = payload.title() != null ? payload.title().trim() : "";
        final String body = payload.body() != null ? payload.body().trim() : "";

        if (!title.isEmpty() && !body.isEmpty()) {
            return "<b>" + escapeHtml(title) + "</b>\n\n" + escapeHtml(body);
        }

        if (!title.isEmpty()) {
            return "<b>" + escapeHtml(title) + "</b>";
        }

        if (!body.isEmpty()) {
            return escapeHtml(body);
        }

        throw new NotificationSendException(false, "Notification payload is empty");
    }

    private static String escapeHtml(String value) {
        return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }

    private static String extractErrorDetail(HttpStatusCodeException e, String botToken) {
        try {
            final TelegramResponse body = e.getResponseBodyAs(TelegramResponse.class);

            if (body != null) {
                final String formatted = formatApiError(body);

                if (formatted != null) {
                    return redactToken(formatted, botToken);
                }
            }
        } catch (RuntimeException _) {
            // Fall back to HTTP status text for non-JSON responses (e.g., proxy pages)
        }

        return redactToken(e.getStatusText(), botToken);
    }

    @Nullable
    private static String formatApiError(TelegramResponse response) {
        if (response.description() == null || response.description().isBlank()) {
            return null;
        }

        final Integer retryAfter = response.parameters() != null
                ? response.parameters().retryAfter()
                : null;

        return retryAfter != null
                ? response.description() + " (retry_after=" + retryAfter + "s)"
                : response.description();
    }

    private static String redactToken(@Nullable String message, String botToken) {
        if (message == null || message.isBlank()) {
            return "unknown error";
        }
        return message.replace(botToken, "***");
    }

    private static boolean isRetryable(HttpStatusCode status) {
        return status.is5xxServerError()
                || status.value() == HttpStatus.REQUEST_TIMEOUT.value()
                || status.value() == HttpStatus.TOO_MANY_REQUESTS.value();
    }


    private record SendMessageRequest(
            @JsonProperty("chat_id") String chatId,
            @JsonProperty("text") String text,
            @JsonProperty("parse_mode") String parseMode,
            @JsonProperty("disable_notification") boolean disableNotification,
            @JsonProperty("link_preview_options") LinkPreviewOptions linkPreviewOptions
    ) {
    }

    private record LinkPreviewOptions(
            @JsonProperty("is_disabled") boolean isDisabled
    ) {
    }

    private record TelegramResponse(
            boolean ok,
            @Nullable String description,
            @Nullable Parameters parameters
    ) {
        private record Parameters(
                @JsonProperty("retry_after") @Nullable Integer retryAfter
        ) {
        }
    }
}
