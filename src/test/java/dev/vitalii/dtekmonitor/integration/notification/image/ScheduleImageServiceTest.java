package dev.vitalii.dtekmonitor.integration.notification.image;

import dev.vitalii.dtekmonitor.core.cache.ScheduleImageCache;
import dev.vitalii.dtekmonitor.core.entity.NotificationPayload.ScheduleData;
import dev.vitalii.dtekmonitor.core.enums.PowerStatus;
import dev.vitalii.dtekmonitor.core.model.Day;
import dev.vitalii.dtekmonitor.integration.notification.image.ScheduleImageService.RenderedImage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ScheduleImageServiceTest {

    private static final ScheduleData SAMPLE_DATA = new ScheduleData(
            Instant.parse("2026-12-17T18:00:00Z"),
            LocalDate.of(2026, 12, 18),
            "GPV27.1",
            "uk",
            Map.of("08:00", PowerStatus.OUTAGE)
    );

    @Mock
    private ScheduleImageCache imageCache;

    @Mock
    private ScheduleImageRenderer imageRenderer;

    @InjectMocks
    private ScheduleImageService service;


    @Test
    void shouldReturnCachedImageWithoutRenderingOnCacheHit() {
        final byte[] cachedBytes = {1, 2, 3, 4};
        when(imageCache.get(SAMPLE_DATA)).thenReturn(Optional.of(cachedBytes));

        final RenderedImage result = service.getOrRender(SAMPLE_DATA);

        assertEquals("schedule_GPV27.1_2026-12-18.png", result.filename());
        assertArrayEquals(cachedBytes, result.bytes());
        verifyNoInteractions(imageRenderer);
        verify(imageCache, never()).put(any(), any());
    }

    @Test
    void shouldRenderAndCacheImageOnCacheMiss() {
        final byte[] renderedBytes = {9, 8, 7, 6};
        when(imageCache.get(SAMPLE_DATA)).thenReturn(Optional.empty());
        when(imageRenderer.renderDayCard(
                any(Day.class),
                any(Day.Group.class),
                eq(SAMPLE_DATA.publishedAt()),
                eq(Locale.forLanguageTag("uk"))
        )).thenReturn(renderedBytes);

        final RenderedImage result = service.getOrRender(SAMPLE_DATA);

        assertEquals("schedule_GPV27.1_2026-12-18.png", result.filename());
        assertArrayEquals(renderedBytes, result.bytes());
        verify(imageCache).put(SAMPLE_DATA, renderedBytes);
    }
}