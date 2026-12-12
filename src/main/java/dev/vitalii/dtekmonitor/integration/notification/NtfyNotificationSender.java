package dev.vitalii.dtekmonitor.integration.notification;

import dev.vitalii.dtekmonitor.core.entity.NotificationChannelConfig;
import dev.vitalii.dtekmonitor.core.entity.NotificationPayload;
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

    private static final MediaType TEXT_PLAIN_UTF8 = new MediaType(MediaType.TEXT_PLAIN, StandardCharsets.UTF_8);

    private final RestClient ntfyRestClient;


    public NtfyNotificationSender(@Qualifier("ntfyRestClient") RestClient ntfyRestClient) {
        this.ntfyRestClient = ntfyRestClient;
    }

    public void send(NotificationChannelConfig.Ntfy config, NotificationPayload payload) {
        try {
            ntfyRestClient.post()
                    .uri(URI.create(config.topicUrl()))
                    .contentType(TEXT_PLAIN_UTF8)
                    .headers(headers -> applyHeaders(headers, config, payload))
                    .body(payload.body() != null ? payload.body() : "")
                    .retrieve()
                    .toBodilessEntity();
        } catch (HttpStatusCodeException e) {
            final HttpStatusCode status = e.getStatusCode();
            throw new NotificationSendException(isRetryable(status), "ntfy returned HTTP " + status.value() + ": " + e.getStatusText(), e);
        } catch (RestClientException e) {
            throw new NotificationSendException(true, "ntfy request failed: " + e.getMessage(), e);
        }
    }

    private static void applyHeaders(HttpHeaders headers, NotificationChannelConfig.Ntfy config, NotificationPayload payload) {
        if (config.token() != null) {
            headers.setBearerAuth(config.token());
        }

        if (payload.title() != null && !payload.title().isBlank()) {
            headers.set("Title", encodeHeader(payload.title()));
        }

        headers.set("Priority", String.valueOf(Math.clamp(payload.priority(), 1, 5)));
    }

    private static String encodeHeader(String value) {
        final String sanitized = value.replace("\r", " ").replace("\n", " ").trim();

        if (StandardCharsets.US_ASCII.newEncoder().canEncode(sanitized)) {
            return sanitized;
        }

        final String encoded = Base64.getEncoder().encodeToString(sanitized.getBytes(StandardCharsets.UTF_8));

        return "=?UTF-8?B?" + encoded + "?=";
    }

    private static boolean isRetryable(HttpStatusCode status) {
        return status.is5xxServerError()
                || status.value() == HttpStatus.REQUEST_TIMEOUT.value()
                || status.value() == HttpStatus.TOO_MANY_REQUESTS.value();
    }
}
