package dev.vitalii.dtekmonitor.integration.notification;

import dev.vitalii.dtekmonitor.core.entity.NotificationChannelConfig;
import dev.vitalii.dtekmonitor.core.entity.NotificationPayload;
import dev.vitalii.dtekmonitor.core.entity.NotificationPayload.ScheduleData;
import dev.vitalii.dtekmonitor.core.enums.PowerStatus;
import dev.vitalii.dtekmonitor.integration.notification.image.ScheduleImageService;
import dev.vitalii.dtekmonitor.integration.notification.image.ScheduleImageService.RenderedImage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Base64;
import java.util.Map;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

@ExtendWith(MockitoExtension.class)
class NtfyNotificationSenderTest {

    private static final String TOPIC_URL = "https://ntfy.example.com/dtek-test";
    private static final NotificationChannelConfig.Ntfy CONFIG =
            new NotificationChannelConfig.Ntfy(TOPIC_URL, "secret-token");

    @Mock
    private ScheduleImageService scheduleImageService;

    private MockRestServiceServer server;
    private NtfyNotificationSender sender;


    @BeforeEach
    void setUp() {
        final RestClient.Builder builder = RestClient.builder();
        this.server = MockRestServiceServer.bindTo(builder).build();
        this.sender = new NtfyNotificationSender(builder.build(), scheduleImageService);
    }

    @Test
    void shouldPostPlainTextWhenScheduleDataIsNull() {
        final NotificationPayload payload = new NotificationPayload(
                "Outage alert",
                "Power is out",
                4
        );

        server.expect(requestTo(TOPIC_URL))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header(HttpHeaders.AUTHORIZATION, "Bearer secret-token"))
                .andExpect(header("Title", "Outage alert"))
                .andExpect(header("Priority", "4"))
                .andExpect(content().contentTypeCompatibleWith(MediaType.TEXT_PLAIN))
                .andExpect(content().string("Power is out"))
                .andRespond(withSuccess());

        sender.send(CONFIG, payload);

        server.verify();
        verifyNoInteractions(scheduleImageService);
    }

    @Test
    void shouldPutPngImageWithEncodedHeadersWhenScheduleDataIsPresent() {
        final ScheduleData scheduleData = new ScheduleData(
                Instant.parse("2026-12-17T18:00:00Z"),
                LocalDate.of(2026, 12, 18),
                "GPV27.1",
                "uk",
                Map.of("08:00", PowerStatus.OUTAGE)
        );
        final String title = "Графік GPV27.1";
        final String body = "08:00 - 09:00\n18:00 - 20:00";
        final NotificationPayload payload = new NotificationPayload(title, body, 3, scheduleData);

        final byte[] pngBytes = {(byte) 0x89, 0x50, 0x4E, 0x47};
        when(scheduleImageService.getOrRender(scheduleData))
                .thenReturn(new RenderedImage("schedule_GPV27.1_2026-12-18.png", pngBytes));

        server.expect(requestTo(TOPIC_URL))
                .andExpect(method(HttpMethod.PUT))
                .andExpect(header(HttpHeaders.AUTHORIZATION, "Bearer secret-token"))
                .andExpect(header("Title", rfc2047(title)))
                .andExpect(header("Priority", "3"))
                .andExpect(header("Filename", "schedule_GPV27.1_2026-12-18.png"))
                .andExpect(header("Message", rfc2047(body)))
                .andExpect(content().contentType(MediaType.IMAGE_PNG))
                .andExpect(content().bytes(pngBytes))
                .andRespond(withSuccess());

        sender.send(CONFIG, payload);

        server.verify();
    }

    private static String rfc2047(String value) {
        return "=?UTF-8?B?" + Base64.getEncoder().encodeToString(value.getBytes(StandardCharsets.UTF_8)) + "?=";
    }
}
