package dev.vitalii.dtekmonitor.integration.notification.telegram.image;

import dev.vitalii.dtekmonitor.core.enums.PowerStatus;
import dev.vitalii.dtekmonitor.core.model.Day;
import dev.vitalii.dtekmonitor.core.util.DtekConstants;
import dev.vitalii.dtekmonitor.core.util.OutageIntervalCalculator;
import dev.vitalii.dtekmonitor.core.util.OutageIntervalCalculator.Interval;
import dev.vitalii.dtekmonitor.core.util.OutageIntervalCalculator.IntervalType;
import dev.vitalii.dtekmonitor.core.util.OutageIntervalCalculator.Summary;
import org.jspecify.annotations.Nullable;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.geom.Arc2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Component
public class ScheduleImageRenderer {

    private static final int WIDTH = 920;
    private static final int OUTER_MARGIN = 25;
    private static final int CARD_PADDING = 34;
    private static final int CARD_ARC = 28;
    private static final int SECTION_GAP = 28;

    private static final int SUMMARY_PADDING_X = 28;
    private static final int SUMMARY_PADDING_Y = 25;
    private static final int PILL_PADDING_X = 34;

    private static final int START_CONTENT_X = OUTER_MARGIN + CARD_PADDING;
    private static final int CONTENT_WIDTH = WIDTH - 2 * START_CONTENT_X;

    private static final int TILES_PER_ROW = 12;
    private static final int TILE_GAP_X = 2;
    private static final int TILE_GAP_Y = 16;
    private static final int TILE_W = 65;
    private static final int TILE_H = 78;
    private static final int TILE_ARC = 4;

    private static final int PILL_H = 44;
    private static final int PILL_GAP_X = 12;
    private static final int PILL_GAP_Y = 12;

    private static final int DOT_SIZE = 18;

    private static final float FONT_SIZE = 24f;
    private static final int CLOCK_ICON_SIZE = (int) FONT_SIZE;


    // Pastel dark-mode palette
    private static final Color BG_OUTER = new Color(0x0E141F);
    private static final Color BG_CARD = new Color(0x131B29);
    private static final Color BG_SUMMARY = new Color(0x1B2435);
    private static final Color BORDER_SUBTLE = new Color(0x263349);

    private static final Color TILE_GREEN = new Color(0x58B881);
    private static final Color TILE_RED = new Color(0xE36B6E);
    private static final Color TILE_AMBER = new Color(0xD9A243);
    private static final Color TILE_UNKNOWN = new Color(0x475569);

    private static final Color BADGE_BG = new Color(0x1E3354);
    private static final Color BADGE_BORDER = new Color(0x355C96);

    private static final Color PILL_OUTAGE_BG = new Color(0x2F2430);
    private static final Color PILL_OUTAGE_BORDER = new Color(0x5E3D46);
    private static final Color PILL_OUTAGE_TEXT = new Color(0xF2B8BA);

    private static final Color PILL_POSSIBLE_BG = new Color(0x332B1E);
    private static final Color PILL_POSSIBLE_BORDER = new Color(0x6E5631);
    private static final Color PILL_POSSIBLE_TEXT = new Color(0xF3D69B);

    private static final Color TEXT_PRIMARY = new Color(0xF8FAFC);
    private static final Color TEXT_SECONDARY = new Color(0x94A3B8);
    private static final Color TEXT_MUTED = new Color(0x7B8CA3);

    private static final DateTimeFormatter UPDATED_FMT =
            DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private final Font fontRegular;
    private final Font fontBold;


    public ScheduleImageRenderer() {
        this.fontRegular = loadFont("fonts/Inter-Regular.ttf");
        this.fontBold = loadFont("fonts/Inter-Bold.ttf");
    }

    public byte[] renderDayCard(
            Day day,
            Day.Group group,
            @Nullable Instant publishedAt,
            Locale locale) {

        final boolean isUk = "uk".equalsIgnoreCase(locale.getLanguage());
        final Labels labels = isUk ? Labels.UK : Labels.EN;
        final Summary summary = OutageIntervalCalculator.calculate(group.hours());

        final int pillRows = countPillRows(summary.intervals());
        final int summaryBoxH = summary.intervals().isEmpty()
                ? 112
                : 78 + (pillRows * PILL_H) + ((pillRows - 1) * PILL_GAP_Y) + 64;

        final int headerBlockH = 132;
        final int gridBlockH = (TILE_H * 2) + TILE_GAP_Y;
        final int footerBlockH = 104;
        final int totalHeight = OUTER_MARGIN * 2
                + CARD_PADDING
                + headerBlockH
                + SECTION_GAP + gridBlockH
                + 30 + summaryBoxH
                + SECTION_GAP + footerBlockH
                + CARD_PADDING;

        final BufferedImage image = new BufferedImage(WIDTH, totalHeight, BufferedImage.TYPE_INT_RGB);
        final Graphics2D g = image.createGraphics();

        try {
            applyQualityHints(g);

            g.setColor(BG_OUTER);
            g.fillRect(0, 0, WIDTH, totalHeight);

            final RoundRectangle2D card = new RoundRectangle2D.Double(
                    OUTER_MARGIN,
                    OUTER_MARGIN,
                    WIDTH - 2. * OUTER_MARGIN,
                    totalHeight - 2. * OUTER_MARGIN,
                    CARD_ARC,
                    CARD_ARC
            );
            g.setColor(BG_CARD);
            g.fill(card);
            g.setColor(BORDER_SUBTLE);
            g.setStroke(new BasicStroke(1.5f));
            g.draw(card);

            int y = OUTER_MARGIN + CARD_PADDING;

            drawHeader(g, new Point(START_CONTENT_X, y), day.date(), group.name(), labels, locale);
            y += headerBlockH;

            g.setColor(BORDER_SUBTLE);
            g.fillRect(OUTER_MARGIN + 1, y, WIDTH - 2 * OUTER_MARGIN - 2, 1);
            y += SECTION_GAP;

            drawHourGrid(g, new Point(START_CONTENT_X, y), group.hours());
            y += gridBlockH + 30;

            drawSummaryBox(g, new Point(START_CONTENT_X, y), summaryBoxH, summary, labels, isUk);
            y += summaryBoxH + SECTION_GAP;

            drawFooter(g, new Point(START_CONTENT_X, y), publishedAt, summary.hasPossibleOutages(), labels);
        } finally {
            g.dispose();
        }

        return toPngBytes(image);
    }

    private void drawHeader(
            Graphics2D g,
            Point p,
            LocalDate date,
            String groupName,
            Labels labels,
            Locale locale) {
        g.setFont(fontBold.deriveFont(38f));
        g.setColor(TEXT_PRIMARY);
        final FontMetrics titleFm = g.getFontMetrics();
        g.drawString(labels.title(), p.x, p.y + titleFm.getAscent());

        final String formattedDate = formatDate(date, locale);
        g.setFont(fontRegular.deriveFont(FONT_SIZE));
        g.setColor(TEXT_SECONDARY);
        g.drawString(formattedDate, p.x, p.y + titleFm.getHeight() + CARD_PADDING);

        g.setFont(fontBold.deriveFont(FONT_SIZE));
        final FontMetrics badgeFm = g.getFontMetrics();
        final int badgeW = badgeFm.stringWidth(groupName) + PILL_H;
        final int badgeH = 52;
        final int badgeX = p.x + CONTENT_WIDTH - badgeW;
        final int badgeY = p.y + 8;

        final RoundRectangle2D badge = new RoundRectangle2D.Double(badgeX, badgeY, badgeW, badgeH, badgeH, badgeH);
        g.setColor(BADGE_BG);
        g.fill(badge);
        g.setColor(BADGE_BORDER);
        g.setStroke(new BasicStroke(1.5f));
        g.draw(badge);

        g.setColor(TEXT_PRIMARY);
        final int textX = badgeX + (badgeW - badgeFm.stringWidth(groupName)) / 2;
        final int textY = badgeY + (badgeH - badgeFm.getHeight()) / 2 + badgeFm.getAscent();
        g.drawString(groupName, textX, textY);
    }

    private void drawHourGrid(Graphics2D g, Point start, @Nullable Map<String, PowerStatus> hours) {
        g.setFont(fontBold.deriveFont(FONT_SIZE));
        final FontMetrics fm = g.getFontMetrics();

        for (int hour = 0; hour < 24; hour++) {
            final int row = hour / TILES_PER_ROW;
            final int col = hour % TILES_PER_ROW;
            final int tileX = start.x + col * (TILE_W + TILE_GAP_X);
            final int tileY = start.y + row * (TILE_H + TILE_GAP_Y);

            final PowerStatus status = hours != null
                    ? hours.get(String.format("%02d:00", hour))
                    : null;

            drawTile(g, tileX, tileY, status);

            final String label = String.format("%02d", hour);
            g.setColor(TEXT_PRIMARY);
            final int tx = tileX + (TILE_W - fm.stringWidth(label)) / 2;
            final int ty = tileY + (TILE_H - fm.getHeight()) / 2 + fm.getAscent();
            g.drawString(label, tx, ty);
        }
    }

    private void drawTile(Graphics2D g, int x, int y, @Nullable PowerStatus status) {
        final Shape tileShape = new RoundRectangle2D.Double(x, y, TILE_W, TILE_H, TILE_ARC, TILE_ARC);

        switch (status) {
            case AVAILABLE -> fillSolidTile(g, tileShape, TILE_GREEN);
            case OUTAGE -> fillSolidTile(g, tileShape, TILE_RED);
            case OUTAGE_FIRST_HALF -> fillSplitTile(g, tileShape, x, y, TILE_RED, TILE_GREEN);
            case OUTAGE_SECOND_HALF -> fillSplitTile(g, tileShape, x, y, TILE_GREEN, TILE_RED);
            case POSSIBLE_OUTAGE -> fillSolidTile(g, tileShape, TILE_AMBER);
            case POSSIBLE_OUTAGE_FIRST_HALF -> fillSplitTile(g, tileShape, x, y, TILE_AMBER, TILE_GREEN);
            case POSSIBLE_OUTAGE_SECOND_HALF -> fillSplitTile(g, tileShape, x, y, TILE_GREEN, TILE_AMBER);
            case null, default -> fillSolidTile(g, tileShape, TILE_UNKNOWN);
        }
    }

    private static void fillSolidTile(Graphics2D g, Shape tileShape, Color color) {
        g.setColor(color);
        g.fill(tileShape);
    }

    private static void fillSplitTile(
            Graphics2D g, Shape tileShape, int x, int y,
            Color leftColor, Color rightColor) {
        final Shape prevClip = g.getClip();
        g.setClip(tileShape);

        final int halfW = TILE_W / 2;
        g.setColor(leftColor);
        g.fillRect(x, y, halfW, TILE_H);
        g.setColor(rightColor);
        g.fillRect(x + halfW, y, TILE_W - halfW, TILE_H);

        g.setClip(prevClip);
    }

    private void drawSummaryBox(
            Graphics2D g,
            Point p,
            int height,
            Summary summary,
            Labels labels,
            boolean isUk) {
        final RoundRectangle2D box = new RoundRectangle2D.Double(p.x, p.y, CONTENT_WIDTH, height, 20, 20);
        g.setColor(BG_SUMMARY);
        g.fill(box);
        g.setColor(BORDER_SUBTLE);
        g.setStroke(new BasicStroke(1.2f));
        g.draw(box);

        final int innerX = p.x + SUMMARY_PADDING_X;
        int curY = p.y + SUMMARY_PADDING_Y;

        g.setFont(fontBold.deriveFont(FONT_SIZE));
        g.setColor(TEXT_PRIMARY);
        final FontMetrics headerFm = g.getFontMetrics();
        g.drawString(labels.outagePeriods(), innerX, curY + headerFm.getAscent());
        curY += headerFm.getHeight() + 18;

        if (summary.intervals().isEmpty()) {
            drawEmptySummary(g, innerX, curY, summary.hasKnownStatus(), labels);
            return;
        }

        final int maxRight = p.x + CONTENT_WIDTH - SUMMARY_PADDING_X;
        curY = drawIntervalPills(g, innerX, curY, maxRight, summary.intervals());
        curY += PILL_H + SUMMARY_PADDING_Y;

        final Color clockColor = summary.hasOutages() ? TILE_RED : TILE_AMBER;
        drawClockIcon(g, new Point(innerX, curY + 2), clockColor);

        g.setFont(fontBold.deriveFont(FONT_SIZE));
        g.setColor(TEXT_PRIMARY);
        g.drawString(formatTotalsLine(summary, labels, isUk), innerX + 36, curY + 22);
    }

    private void drawEmptySummary(
            Graphics2D g,
            int x,
            int y,
            boolean hasKnownStatus,
            Labels labels) {
        g.setFont(fontBold.deriveFont(22f));
        g.setColor(hasKnownStatus ? TILE_GREEN : TEXT_SECONDARY);
        final String emptyLabel = hasKnownStatus ? labels.noOutages() : labels.unavailable();
        g.drawString(emptyLabel, x, y + 22);
    }

    private int drawIntervalPills(
            Graphics2D g,
            int startX,
            int startY,
            int maxRight,
            List<Interval> intervals) {
        g.setFont(fontRegular.deriveFont(21f));
        final FontMetrics pillFm = g.getFontMetrics();

        int pillX = startX;
        int curY = startY;

        for (Interval interval : intervals) {
            final String rangeText = interval.formattedRange();
            final int pillW = pillFm.stringWidth(rangeText) + PILL_PADDING_X;

            if (pillX > startX && pillX + pillW > maxRight) {
                pillX = startX;
                curY += PILL_H + PILL_GAP_Y;
            }

            final PillStyle style = PillStyle.forType(interval.type());
            drawIntervalPill(g, pillX, curY, pillW, rangeText, style, pillFm);

            pillX += pillW + PILL_GAP_X;
        }

        return curY;
    }

    private static void drawIntervalPill(
            Graphics2D g,
            int x,
            int y,
            int width,
            String text,
            PillStyle style,
            FontMetrics fm) {
        final RoundRectangle2D pill = new RoundRectangle2D.Double(x, y, width, PILL_H, PILL_H, PILL_H);

        g.setColor(style.background());
        g.fill(pill);
        g.setColor(style.border());
        g.setStroke(new BasicStroke(1.2f));
        g.draw(pill);

        g.setColor(style.text());
        final int tx = x + (width - fm.stringWidth(text)) / 2;
        final int ty = y + (PILL_H - fm.getHeight()) / 2 + fm.getAscent();
        g.drawString(text, tx, ty);
    }

    private void drawFooter(
            Graphics2D g, Point p,
            @Nullable Instant publishedAt, boolean showPossibleLegend, Labels labels) {

        g.setColor(BORDER_SUBTLE);
        g.fillRect(p.x, p.y, CONTENT_WIDTH, 1);

        final int legendY = p.y + OUTER_MARGIN;
        g.setFont(fontRegular.deriveFont(20f));
        final FontMetrics fm = g.getFontMetrics();

        int curX = p.x;
        curX = drawLegendItem(g, new Point(curX, legendY), TILE_GREEN, null, labels.powerOn(), fm);
        curX = drawLegendItem(g, new Point(curX + SUMMARY_PADDING_X, legendY), TILE_RED, null, labels.noPower(), fm);
        if (showPossibleLegend) {
            curX = drawLegendItem(g, new Point(curX + SUMMARY_PADDING_X, legendY), TILE_AMBER, null, labels.possible(), fm);
        }
        drawLegendItem(g, new Point(curX + SUMMARY_PADDING_X, legendY), TILE_GREEN, TILE_RED, labels.halfHour(), fm);

        if (publishedAt != null) {
            final String updated = labels.updated() + ": "
                    + UPDATED_FMT.format(publishedAt.atZone(DtekConstants.KYIV_ZONE));
            g.setFont(fontRegular.deriveFont(18f));
            g.setColor(TEXT_MUTED);
            g.drawString(updated, p.x, legendY + 56);
        }
    }

    private int drawLegendItem(
            Graphics2D g, Point p,
            Color leftColor, @Nullable Color rightColor, String label, FontMetrics fm) {

        if (rightColor == null) {
            g.setColor(leftColor);
            g.fillOval(p.x, p.y, DOT_SIZE, DOT_SIZE);
        } else {
            g.setColor(leftColor);
            g.fill(new Arc2D.Double(p.x, p.y, DOT_SIZE, DOT_SIZE, 90, 180, Arc2D.PIE));
            g.setColor(rightColor);
            g.fill(new Arc2D.Double(p.x, p.y, DOT_SIZE, DOT_SIZE, 270, 180, Arc2D.PIE));
        }

        g.setColor(TEXT_SECONDARY);
        final int textX = p.x + DOT_SIZE + 10;
        final int textY = p.y + (DOT_SIZE - fm.getHeight()) / 2 + fm.getAscent();
        g.drawString(label, textX, textY);

        return textX + fm.stringWidth(label);
    }

    private void drawClockIcon(Graphics2D g, Point p, Color color) {
        g.setColor(color);
        g.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawOval(p.x, p.y, CLOCK_ICON_SIZE, CLOCK_ICON_SIZE);
        final int cx = p.x + CLOCK_ICON_SIZE / 2;
        final int cy = p.y + CLOCK_ICON_SIZE / 2;
        g.drawLine(cx, cy, cx, cy - 6);
        g.drawLine(cx, cy, cx + 5, cy + 3);
    }

    private int countPillRows(List<Interval> intervals) {
        if (intervals.isEmpty()) {
            return 0;
        }

        final BufferedImage scratch = new BufferedImage(1, 1, BufferedImage.TYPE_INT_RGB);
        final Graphics2D g = scratch.createGraphics();
        try {
            applyQualityHints(g);
            g.setFont(fontRegular.deriveFont(21f));
            return getRows(intervals, g);
        } finally {
            g.dispose();
        }
    }

    private static int getRows(List<Interval> intervals, Graphics2D g) {
        final FontMetrics fm = g.getFontMetrics();
        final int maxRowWidth = CONTENT_WIDTH - 2 * SUMMARY_PADDING_X;
        int rows = 1;
        int currentWidth = 0;

        for (Interval interval : intervals) {
            final int pillW = fm.stringWidth(interval.formattedRange()) + PILL_PADDING_X;
            if (currentWidth > 0 && currentWidth + PILL_GAP_X + pillW > maxRowWidth) {
                rows++;
                currentWidth = pillW;
            } else {
                currentWidth = currentWidth == 0 ? pillW : currentWidth + PILL_GAP_X + pillW;
            }
        }
        return rows;
    }

    private static String formatTotalsLine(Summary summary, Labels labels, boolean isUk) {
        if (summary.hasOutages() && summary.hasPossibleOutages()) {
            return labels.withoutPower() + ": " + formatDuration(summary.totalOutage(), isUk)
                    + " · " + labels.possible() + ": " + formatDuration(summary.totalPossibleOutage(), isUk);
        }

        if (summary.hasOutages()) {
            return labels.withoutPower() + ": " + formatDuration(summary.totalOutage(), isUk);
        }

        return labels.possibleOutages() + ": " + formatDuration(summary.totalPossibleOutage(), isUk);
    }

    private static String formatDate(LocalDate date, Locale locale) {
        final String pattern = "uk".equalsIgnoreCase(locale.getLanguage())
                ? "EEEE, d MMMM yyyy"
                : "EEEE, MMMM d, yyyy";
        final String formatted = date.format(DateTimeFormatter.ofPattern(pattern, locale));
        return formatted.isEmpty()
                ? formatted
                : Character.toUpperCase(formatted.charAt(0)) + formatted.substring(1);
    }

    private static String formatDuration(Duration duration, boolean isUk) {
        final long hours = duration.toHours();
        final long minutes = duration.toMinutesPart();

        if (isUk) {
            return minutes == 0
                    ? hours + " год"
                    : hours + " год " + minutes + " хв";
        }
        return minutes == 0
                ? hours + "h"
                : hours + "h " + minutes + "m";
    }

    private static Font loadFont(String classpathLocation) {
        try (InputStream in = new ClassPathResource(classpathLocation).getInputStream()) {
            return Font.createFont(Font.TRUETYPE_FONT, in);
        } catch (FontFormatException | IOException _) {
            return new Font(
                    Font.SANS_SERIF,
                    classpathLocation.toLowerCase(Locale.ROOT).contains("bold")
                            ? Font.BOLD
                            : Font.PLAIN, 20
            );
        }
    }

    private static void applyQualityHints(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
    }

    private static byte[] toPngBytes(BufferedImage image) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            ImageIO.write(image, "png", out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to encode schedule image as PNG", e);
        }
    }


    private record PillStyle(
            Color background,
            Color border,
            Color text
    ) {
        static final PillStyle OUTAGE = new PillStyle(PILL_OUTAGE_BG, PILL_OUTAGE_BORDER, PILL_OUTAGE_TEXT);
        static final PillStyle POSSIBLE = new PillStyle(PILL_POSSIBLE_BG, PILL_POSSIBLE_BORDER, PILL_POSSIBLE_TEXT);

        static PillStyle forType(IntervalType type) {
            return type == IntervalType.POSSIBLE_OUTAGE ? POSSIBLE : OUTAGE;
        }
    }

    private record Labels(
            String title,
            String outagePeriods,
            String noOutages,
            String unavailable,
            String withoutPower,
            String possibleOutages,
            String powerOn,
            String noPower,
            String possible,
            String halfHour,
            String updated
    ) {
        static final Labels UK = new Labels(
                "Графік відключень",
                "Періоди відключень",
                "Без відключень",
                "Дані відсутні",
                "Без світла",
                "Можливі відключення",
                "Є світло",
                "Немає світла",
                "Можливо",
                "Півгодини",
                "Оновлено"
        );

        static final Labels EN = new Labels(
                "Outage Schedule",
                "Outage periods",
                "No outages scheduled",
                "Schedule unavailable",
                "Without power",
                "Possible outages",
                "Power on",
                "Outage",
                "Possible",
                "Half hour",
                "Updated"
        );
    }
}
