package dev.vitalii.dtekmonitor.integration.notification.telegram.image;

import dev.vitalii.dtekmonitor.core.enums.PowerStatus;
import dev.vitalii.dtekmonitor.core.model.Day;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.ConfigDataApplicationContextInitializer;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringJUnitConfig(
        classes = ScheduleImageRenderer.class,
        initializers = ConfigDataApplicationContextInitializer.class
)
class ScheduleImageRendererTest {

    private static final Path PREVIEW_DIR = Path.of("target", "schedule-previews");

    private static final LocalDate SAMPLE_DATE = LocalDate.of(2026, 12, 17);
    private static final Instant PUBLISHED_AT = Instant.parse("2026-12-16T18:07:00Z");

    @Autowired
    private ScheduleImageRenderer renderer;

    @Autowired
    private Environment environment;


    @Test
    void shouldRenderValidPngForUkrainianAndEnglishLocales() throws IOException {
        final Map<String, PowerStatus> hours = fullDayAvailable();
        hours.put("00:00", PowerStatus.OUTAGE);
        hours.put("01:00", PowerStatus.OUTAGE);
        hours.put("08:00", PowerStatus.OUTAGE);
        hours.put("09:00", PowerStatus.OUTAGE);
        hours.put("10:00", PowerStatus.OUTAGE);
        hours.put("11:00", PowerStatus.OUTAGE);
        hours.put("12:00", PowerStatus.OUTAGE);
        hours.put("13:00", PowerStatus.OUTAGE);
        hours.put("17:00", PowerStatus.OUTAGE_SECOND_HALF);
        hours.put("18:00", PowerStatus.OUTAGE);
        hours.put("19:00", PowerStatus.OUTAGE);
        hours.put("20:00", PowerStatus.OUTAGE);
        hours.put("21:00", PowerStatus.OUTAGE);
        hours.put("22:00", PowerStatus.OUTAGE);

        final Day.Group group = new Day.Group("GPV27.1", hours);
        final Day day = new Day(SAMPLE_DATE, List.of(group));

        final byte[] ukBytes = renderer.renderDayCard(day, group, PUBLISHED_AT, Locale.forLanguageTag("uk"));
        final byte[] enBytes = renderer.renderDayCard(day, group, PUBLISHED_AT, Locale.ENGLISH);

        savePreview("sample-uk.png", ukBytes);
        savePreview("sample-en.png", enBytes);

        final BufferedImage ukImage = decodePng(ukBytes);
        final BufferedImage enImage = decodePng(enBytes);

        assertEquals(920, ukImage.getWidth());
        assertEquals(920, enImage.getWidth());
        assertEquals(ukImage.getHeight(), enImage.getHeight());
    }

    @Test
    void shouldIncreaseHeightWhenIntervalPillsWrapToMultipleRows() throws IOException {
        final Map<String, PowerStatus> singleIntervalHours = fullDayAvailable();
        singleIntervalHours.put("08:00", PowerStatus.OUTAGE);

        final Map<String, PowerStatus> manyIntervalsHours = fullDayAvailable();
        for (int hour = 0; hour < 12; hour += 2) {
            manyIntervalsHours.put(String.format("%02d:00", hour), PowerStatus.OUTAGE);
        }

        final Day.Group singleGroup = new Day.Group("GPV27.1", singleIntervalHours);
        final Day.Group manyGroup = new Day.Group("GPV27.1", manyIntervalsHours);

        final byte[] compactBytes = renderer.renderDayCard(
                new Day(SAMPLE_DATE, List.of(singleGroup)), singleGroup, PUBLISHED_AT, Locale.forLanguageTag("uk")
        );
        final byte[] wrappedBytes = renderer.renderDayCard(
                new Day(SAMPLE_DATE, List.of(manyGroup)), manyGroup, PUBLISHED_AT, Locale.forLanguageTag("uk")
        );

        savePreview("wrapped-pills-uk.png", wrappedBytes);

        final BufferedImage compact = decodePng(compactBytes);
        final BufferedImage wrapped = decodePng(wrappedBytes);

        assertTrue(wrapped.getHeight() > compact.getHeight());
    }

    @Test
    void shouldRenderAllPowerStatusesWithoutError() throws IOException {
        final Map<String, PowerStatus> hours = fullDayAvailable();
        hours.put("01:00", PowerStatus.OUTAGE);
        hours.put("02:00", PowerStatus.OUTAGE_FIRST_HALF);
        hours.put("03:00", PowerStatus.OUTAGE_SECOND_HALF);
        hours.put("04:00", PowerStatus.POSSIBLE_OUTAGE);
        hours.put("05:00", PowerStatus.POSSIBLE_OUTAGE_FIRST_HALF);
        hours.put("06:00", PowerStatus.POSSIBLE_OUTAGE_SECOND_HALF);
        hours.put("07:00", PowerStatus.OUTAGE);

        final Day.Group group = new Day.Group("GPV27.1", hours);
        final byte[] bytes = renderer.renderDayCard(
                new Day(SAMPLE_DATE, List.of(group)), group, PUBLISHED_AT, Locale.forLanguageTag("uk")
        );

        savePreview("all-statuses-uk.png", bytes);

        final BufferedImage image = decodePng(bytes);
        assertTrue(image.getHeight() > 0);
    }

    @Test
    void shouldRenderCompactCardWhenNoOutagesOrUnavailableAndNullPublishedAt() throws IOException {
        final Day.Group availableGroup = new Day.Group("GPV27.1", fullDayAvailable());
        final Day.Group emptyGroup = new Day.Group("GPV27.1", Map.of());

        final byte[] noOutagesBytes = renderer.renderDayCard(
                new Day(SAMPLE_DATE, List.of(availableGroup)), availableGroup, null, Locale.forLanguageTag("uk")
        );
        final byte[] unavailableBytes = renderer.renderDayCard(
                new Day(SAMPLE_DATE, List.of(emptyGroup)), emptyGroup, null, Locale.forLanguageTag("uk")
        );

        savePreview("no-outages-uk.png", noOutagesBytes);
        savePreview("unavailable-uk.png", unavailableBytes);

        final BufferedImage noOutages = decodePng(noOutagesBytes);
        final BufferedImage unavailable = decodePng(unavailableBytes);

        assertEquals(noOutages.getHeight(), unavailable.getHeight());
    }

    private static Map<String, PowerStatus> fullDayAvailable() {
        final Map<String, PowerStatus> hours = new LinkedHashMap<>();
        for (int hour = 0; hour < 24; hour++) {
            hours.put(String.format("%02d:00", hour), PowerStatus.AVAILABLE);
        }
        return hours;
    }

    private void savePreview(String filename, byte[] bytes) throws IOException {
        if (!environment.acceptsProfiles(Profiles.of("dev"))) {
            return;
        }

        Files.createDirectories(PREVIEW_DIR);
        Files.write(PREVIEW_DIR.resolve(filename), bytes);
    }

    private static BufferedImage decodePng(byte[] bytes) throws IOException {
        assertNotNull(bytes);
        assertTrue(bytes.length > 8);
        final BufferedImage image = ImageIO.read(new ByteArrayInputStream(bytes));
        assertNotNull(image, "Generated bytes must decode as a valid PNG image");
        return image;
    }
}