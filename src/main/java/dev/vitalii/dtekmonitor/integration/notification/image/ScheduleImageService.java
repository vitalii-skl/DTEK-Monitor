package dev.vitalii.dtekmonitor.integration.notification.image;

import dev.vitalii.dtekmonitor.core.cache.ScheduleImageCache;
import dev.vitalii.dtekmonitor.core.entity.NotificationPayload.ScheduleData;
import dev.vitalii.dtekmonitor.core.model.Day;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

@RequiredArgsConstructor
@Service
public class ScheduleImageService {

    private final ScheduleImageCache imageCache;
    private final ScheduleImageRenderer imageRenderer;


    public RenderedImage getOrRender(ScheduleData scheduleData) {
        final byte[] pngBytes = imageCache.get(scheduleData)
                .orElseGet(() -> {
                    final byte[] rendered = render(scheduleData);
                    imageCache.put(scheduleData, rendered);
                    return rendered;
                });

        return new RenderedImage(filenameFor(scheduleData), pngBytes);
    }

    private byte[] render(ScheduleData scheduleData) {
        final Day.Group group = new Day.Group(scheduleData.group(), scheduleData.hours());
        final Day day = new Day(scheduleData.date(), List.of(group));

        return imageRenderer.renderDayCard(
                day,
                group,
                scheduleData.publishedAt(),
                Locale.forLanguageTag(scheduleData.locale())
        );
    }

    private static String filenameFor(ScheduleData scheduleData) {
        return "schedule_" + scheduleData.group() + "_" + scheduleData.date() + ".png";
    }

    public record RenderedImage(
            String filename,
            byte[] bytes
    ) {
        @Override
        public boolean equals(Object o) {
            if (!(o instanceof RenderedImage(String otherFilename, byte[] otherBytes))) {
                return false;
            }
            return Objects.equals(filename, otherFilename) && Arrays.equals(bytes, otherBytes);
        }

        @Override
        public int hashCode() {
            return Objects.hash(filename, Arrays.hashCode(bytes));
        }

        @NonNull
        @Override
        public String toString() {
            final int size = bytes != null ? bytes.length : 0;
            return "RenderedImage[filename=" + filename + ", bytes=" + size + " bytes]";
        }
    }
}
