package dev.vitalii.dtekmonitor.integration.notification;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import dev.vitalii.dtekmonitor.core.cache.TelegramScheduleImageCache;
import dev.vitalii.dtekmonitor.core.config.TelegramNotificationProperties;
import dev.vitalii.dtekmonitor.core.entity.NotificationChannelConfig;
import dev.vitalii.dtekmonitor.core.entity.NotificationPayload;
import dev.vitalii.dtekmonitor.core.entity.NotificationPayload.ScheduleData;
import dev.vitalii.dtekmonitor.core.model.Day;
import dev.vitalii.dtekmonitor.integration.notification.telegram.image.ScheduleImageRenderer;
import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.client.MultipartBodyBuilder;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.net.URI;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Supplier;

@Component
public class TelegramNotificationSender {

    private static final String PARSE_MODE_HTML = "HTML";
    private static final int MAX_CAPTION_LENGTH = 1024;
    private static final LinkPreviewOptions DISABLED_LINK_PREVIEW = new LinkPreviewOptions(true);

    private final RestClient restClient;
    private final TelegramNotificationProperties properties;
    private final TelegramScheduleImageCache imageCache;
    private final ScheduleImageRenderer imageRenderer;


    public TelegramNotificationSender(
            @Qualifier("telegramRestClient") RestClient restClient,
            TelegramNotificationProperties properties,
            TelegramScheduleImageCache imageCache,
            ScheduleImageRenderer imageRenderer) {
        this.restClient = restClient;
        this.properties = properties;
        this.imageCache = imageCache;
        this.imageRenderer = imageRenderer;
    }

    public void send(NotificationChannelConfig.Telegram config, NotificationPayload payload) {
        final String botToken = properties.botToken();

        if (botToken == null) {
            throw new NotificationSendException(false, "Telegram bot token is not configured");
        }

        if (config.chatId() == null) {
            throw new NotificationSendException(false, "Telegram chatId is blank");
        }

        final String formattedText = formatMessage(payload);
        final boolean silent = payload.priority() <= 2;
        final ScheduleData scheduleData = payload.scheduleData();

        if (scheduleData == null) {
            sendTextMessage(botToken, config.chatId(), formattedText, silent);
            return;
        }

        final boolean captionFits = formattedText.length() <= MAX_CAPTION_LENGTH;
        final String caption = captionFits ? formattedText : formatTitleOnly(payload);

        sendPhoto(botToken, config.chatId(), scheduleData, caption, silent);

        if (!captionFits) {
            sendTextMessage(botToken, config.chatId(), formattedText, true);
        }
    }

    private void sendTextMessage(
            String botToken,
            String chatId,
            String text,
            boolean disableNotification) {
        final SendMessageRequest request = new SendMessageRequest(
                chatId,
                text,
                PARSE_MODE_HTML,
                disableNotification,
                DISABLED_LINK_PREVIEW
        );

        final URI uri = methodUri(botToken, "sendMessage");

        executeTelegramCall(
                botToken,
                () -> postRequest(
                        uri,
                        MediaType.APPLICATION_JSON,
                        request,
                        TelegramResponse.class
                )
        );
    }

    @Nullable
    private <T extends TelegramStatusResponse> T postRequest(
            URI uri,
            MediaType contentType,
            Object request,
            Class<T> responseClass) {
        return restClient.post()
                .uri(uri)
                .contentType(contentType)
                .body(request)
                .retrieve()
                .body(responseClass);
    }

    private void sendPhoto(
            String botToken,
            String chatId,
            ScheduleData scheduleData,
            @Nullable String caption,
            boolean disableNotification) {
        final URI uri = methodUri(botToken, "sendPhoto");
        final Optional<String> cachedFileId = imageCache.get(
                scheduleData.publishedAt(), scheduleData.date(), scheduleData.group(), scheduleData.locale()
        );

        if (cachedFileId.isPresent()) {
            final SendPhotoRequest request = new SendPhotoRequest(
                    chatId,
                    cachedFileId.get(),
                    caption,
                    caption != null ? PARSE_MODE_HTML : null,
                    disableNotification
            );

            executeTelegramCall(
                    botToken,
                    () -> postRequest(
                            uri,
                            MediaType.APPLICATION_JSON,
                            request,
                            TelegramMessageResponse.class
                    )
            );
            return;
        }

        final MultipartBodyBuilder builder = new MultipartBodyBuilder();

        builder.part("chat_id", chatId);
        builder.part("disable_notification", String.valueOf(disableNotification));

        if (caption != null) {
            builder.part("caption", caption);
            builder.part("parse_mode", PARSE_MODE_HTML);
        }

        builder
                .part(
                        "photo",
                        new ByteArrayResource(renderCard(scheduleData)),
                        MediaType.IMAGE_PNG
                )
                .filename(filenameFor(scheduleData));

        final TelegramMessageResponse response = executeTelegramCall(
                botToken,
                () -> postRequest(
                        uri,
                        MediaType.MULTIPART_FORM_DATA,
                        builder.build(),
                        TelegramMessageResponse.class
                )
        );

        extractLargestFileId(response.result())
                .ifPresent(
                        fileId -> imageCache.put(
                                scheduleData.publishedAt(),
                                scheduleData.date(),
                                scheduleData.group(),
                                scheduleData.locale(),
                                fileId
                        )
                );
    }

    private <T extends TelegramStatusResponse> T executeTelegramCall(
            String botToken,
            Supplier<@Nullable T> call) {
        try {
            final T response = call.get();

            if (response == null) {
                throw new NotificationSendException(true, "Telegram returned an empty response body");
            }

            if (!response.ok()) {
                final String detail = redactToken(formatApiError(response), botToken);
                throw new NotificationSendException(false, "Telegram API rejected message: " + detail);
            }

            return response;
        } catch (HttpStatusCodeException e) {
            final HttpStatusCode status = e.getStatusCode();
            final String detail = extractErrorDetail(e, botToken);

            throw new NotificationSendException(
                    isRetryable(status),
                    "Telegram returned HTTP " + status.value() + ": " + detail
            );
        } catch (RestClientException e) {
            final String detail = redactToken(e.getMessage(), botToken);

            throw new NotificationSendException(
                    true,
                    "Telegram request failed (" + e.getClass().getSimpleName() + "): " + detail
            );
        }
    }

    private byte[] renderCard(ScheduleData scheduleData) {
        final Day.Group group = new Day.Group(scheduleData.group(), scheduleData.hours());
        final Day day = new Day(scheduleData.date(), List.of(group));

        return imageRenderer.renderDayCard(
                day,
                group,
                scheduleData.publishedAt(),
                Locale.forLanguageTag(scheduleData.locale())
        );
    }

    private URI methodUri(String botToken, String method) {
        return URI.create(properties.baseUrl() + "/bot" + botToken + "/" + method);
    }

    private static String filenameFor(ScheduleData scheduleData) {
        return "schedule_" + scheduleData.group() + "_" + scheduleData.date() + ".png";
    }

    private static Optional<String> extractLargestFileId(@Nullable TelegramMessage message) {
        if (message == null || message.photo() == null || message.photo().isEmpty()) {
            return Optional.empty();
        }

        return Optional.ofNullable(message.photo().getLast().fileId());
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

    @Nullable
    private static String formatTitleOnly(NotificationPayload payload) {
        final String title = payload.title() != null
                ? payload.title().trim()
                : "";

        return title.isEmpty()
                ? null
                : "<b>" + escapeHtml(title) + "</b>";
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
    private static String formatApiError(TelegramStatusResponse response) {
        final String description = response.description();
        if (description == null || description.isBlank()) {
            return null;
        }

        final Parameters parameters = response.parameters();
        final Integer retryAfter = parameters != null
                ? parameters.retryAfter()
                : null;

        return retryAfter != null
                ? description + " (retry_after=" + retryAfter + "s)"
                : description;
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

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private record SendPhotoRequest(
            @JsonProperty("chat_id") String chatId,
            @JsonProperty("photo") String photo,
            @JsonProperty("caption") @Nullable String caption,
            @JsonProperty("parse_mode") @Nullable String parseMode,
            @JsonProperty("disable_notification") boolean disableNotification
    ) {
    }

    private interface TelegramStatusResponse {

        boolean ok();

        @Nullable String description();

        @Nullable Parameters parameters();
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record TelegramResponse(
            boolean ok,
            @Nullable String description,
            @Nullable Parameters parameters) implements TelegramStatusResponse {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record TelegramMessageResponse(
            boolean ok,
            @Nullable String description,
            @Nullable Parameters parameters,
            @Nullable TelegramMessage result) implements TelegramStatusResponse {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record TelegramMessage(
            @Nullable List<Photo> photo
    ) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record Photo(
            @JsonProperty("file_id") String fileId
    ) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record Parameters(
            @JsonProperty("retry_after") @Nullable Integer retryAfter
    ) {
    }
}
