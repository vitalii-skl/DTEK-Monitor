package dev.vitalii.dtekmonitor.integration.notification;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import dev.vitalii.dtekmonitor.core.config.TelegramNotificationProperties;
import jakarta.annotation.PreDestroy;
import lombok.extern.log4j.Log4j2;
import org.jspecify.annotations.Nullable;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

@Log4j2
@ConditionalOnProperty(name = "dtek.notifications.telegram.polling-enabled", havingValue = "true")
@Component
public class TelegramUpdatePoller {

    private static final long POLL_TIMEOUT_SECONDS = 25;
    private static final Duration RETRY_DELAY = Duration.ofSeconds(5);

    private final TelegramNotificationProperties properties;
    private final RestClient restClient;
    private final TelegramUpdateHandler updateHandler;
    private final AtomicBoolean running = new AtomicBoolean(false);

    private long offset = 0;


    public TelegramUpdatePoller(
            TelegramNotificationProperties properties,
            TelegramUpdateHandler updateHandler) {
        this.properties = properties;
        this.updateHandler = updateHandler;

        final HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();

        final JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(Duration.ofSeconds(POLL_TIMEOUT_SECONDS + 10));

        this.restClient = RestClient.builder()
                .requestFactory(requestFactory)
                .build();
    }

    @EventListener(ApplicationReadyEvent.class)
    public void start() {
        if (properties.botToken() == null) {
            log.warn("Telegram polling is enabled, but bot token is not configured");
            return;
        }

        if (running.compareAndSet(false, true)) {
            Thread.ofVirtual().name("telegram-poller").start(this::pollLoop);
            log.info("Started Telegram long-polling worker");
        }
    }

    @PreDestroy
    public void stop() {
        running.set(false);
    }

    private void pollLoop() {
        final String botToken = properties.botToken();
        final String baseUrl = properties.baseUrl() + "/bot" + botToken + "/getUpdates";

        while (running.get()) {
            pollOnce(baseUrl, botToken);
        }
    }

    private void pollOnce(String baseUrl, @Nullable String botToken) {
        try {
            final UpdateResponse response = restClient.get()
                    .uri(baseUrl + "?offset={offset}&timeout={timeout}&allowed_updates=[\"message\"]", offset, POLL_TIMEOUT_SECONDS)
                    .retrieve()
                    .body(UpdateResponse.class);

            if (response == null || !response.ok() || response.result() == null) {
                return;
            }

            processUpdates(response.result());
        } catch (Exception e) {
            if (!running.get()) {
                return;
            }

            final String detail = e.getMessage() != null && botToken != null
                    ? e.getMessage().replace(botToken, "***")
                    : e.getClass().getSimpleName();

            log.warn("Telegram polling failed, retrying in {}s: {}", RETRY_DELAY.toSeconds(), detail);
            sleepQuietly();
        }
    }

    private void processUpdates(List<Update> updates) {
        for (Update update : updates) {
            offset = update.updateId() + 1;

            if (update.message() != null && update.message().chat() != null) {
                handleSafely(
                        update.updateId(),
                        update.message().chat().id(),
                        update.message().text()
                );
            }
        }
    }

    private void handleSafely(long updateId, long chatId, @Nullable String text) {
        try {
            updateHandler.handle(chatId, text);
        } catch (Exception e) {
            log.error("Failed to process Telegram update {}", updateId, e);
        }
    }

    private void sleepQuietly() {
        try {
            Thread.sleep(RETRY_DELAY);
        } catch (InterruptedException _) {
            Thread.currentThread().interrupt();
            running.set(false);
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record UpdateResponse(
            boolean ok,
            @Nullable List<Update> result) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record Update(
            @JsonProperty("update_id") long updateId,
            @Nullable Message message) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record Message(
            @Nullable Chat chat,
            @Nullable String text) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record Chat(
            long id) {
    }
}
