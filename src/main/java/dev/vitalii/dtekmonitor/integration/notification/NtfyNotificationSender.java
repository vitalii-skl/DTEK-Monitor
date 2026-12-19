package dev.vitalii.dtekmonitor.integration.notification;

import dev.vitalii.dtekmonitor.core.entity.NotificationChannelConfig;
import dev.vitalii.dtekmonitor.core.entity.NotificationPayload;
import dev.vitalii.dtekmonitor.core.entity.NotificationPayload.ScheduleData;
import dev.vitalii.dtekmonitor.integration.notification.image.ScheduleImageService;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Component
public class NtfyNotificationSender {

    private static final String HEADER_TITLE = "Title";
    private static final String HEADER_PRIORITY = "Priority";
    private static final String HEADER_FILENAME = "Filename";
    private static final String HEADER_MESSAGE = "Message";

    private static final MediaType TEXT_PLAIN_UTF8 = new MediaType(MediaType.TEXT_PLAIN, StandardCharsets.UTF_8);

    private final RestClient ntfyRestClient;
    private final ScheduleImageService scheduleImageService;


    public NtfyNotificationSender(
            @Qualifier("ntfyRestClient") RestClient ntfyRestClient,
            ScheduleImageService scheduleImageService) {
        this.ntfyRestClient = ntfyRestClient;
        this.scheduleImageService = scheduleImageService;
    }

    public void send(NotificationChannelConfig.Ntfy config, NotificationPayload payload) {
        final ScheduleData scheduleData = payload.scheduleData();

        try {
            if (scheduleData == null) {
                sendText(config, payload);
            } else {
                sendWithImage(config, payload, scheduleData);
            }
        } catch (HttpStatusCodeException e) {
            final HttpStatusCode status = e.getStatusCode();
            throw new NotificationSendException(
                    isRetryable(status),
                    "ntfy returned HTTP " + status.value() + ": " + e.getStatusText(),
                    e
            );
        } catch (RestClientException e) {
            throw new NotificationSendException(true, "ntfy request failed: " + e.getMessage(), e);
        }
    }

    private void sendText(NotificationChannelConfig.Ntfy config, NotificationPayload payload) {
        ntfyRestClient.post()
                .uri(URI.create(config.topicUrl()))
                .contentType(TEXT_PLAIN_UTF8)
                .headers(headers -> applyBaseHeaders(headers, config, payload))
                .body(payload.body() != null ? payload.body() : "")
                .retrieve()
                .toBodilessEntity();
    }

    private void sendWithImage(
            NotificationChannelConfig.Ntfy config,
            NotificationPayload payload,
            ScheduleData scheduleData) {
        final ScheduleImageService.RenderedImage image = scheduleImageService.getOrRender(scheduleData);

        ntfyRestClient.put()
                .uri(URI.create(config.topicUrl()))
                .contentType(MediaType.IMAGE_PNG)
                .headers(headers -> {
                    applyBaseHeaders(headers, config, payload);
                    headers.set(HEADER_FILENAME, image.filename());

                    if (payload.body() != null && !payload.body().isBlank()) {
                        headers.set(HEADER_MESSAGE, encodeMultilineHeader(payload.body()));
                    }
                })
                .body(image.bytes())
                .retrieve()
                .toBodilessEntity();
    }

    private static void applyBaseHeaders(
            HttpHeaders headers,
            NotificationChannelConfig.Ntfy config,
            NotificationPayload payload) {
        if (config.token() != null) {
            headers.setBearerAuth(config.token());
        }

        if (payload.title() != null && !payload.title().isBlank()) {
            headers.set(HEADER_TITLE, encodeSingleLineHeader(payload.title()));
        }

        headers.set(HEADER_PRIORITY, String.valueOf(Math.clamp(payload.priority(), 1, 5)));
    }

    private static String encodeSingleLineHeader(String value) {
        final String sanitized = value
                .replace("\r", " ")
                .replace("\n", " ")
                .trim();

        if (StandardCharsets.US_ASCII.newEncoder().canEncode(sanitized)) {
            return sanitized;
        }

        return toRfc2047Base64(sanitized);
    }

    private static String encodeMultilineHeader(String value) {
        final String normalized = value
                .replace("\r\n", "\n")
                .replace("\r", "\n")
                .trim();

        if (!normalized.contains("\n") && StandardCharsets.US_ASCII.newEncoder().canEncode(normalized)) {
            return normalized;
        }

        return toRfc2047Base64(normalized);
    }

    private static String toRfc2047Base64(String value) {
        final String encoded = Base64
                .getEncoder()
                .encodeToString(value.getBytes(StandardCharsets.UTF_8));

        return "=?UTF-8?B?" + encoded + "?=";
    }

    private static boolean isRetryable(HttpStatusCode status) {
        return status.is5xxServerError()
                || status.value() == HttpStatus.REQUEST_TIMEOUT.value()
                || status.value() == HttpStatus.TOO_MANY_REQUESTS.value();
    }
}
