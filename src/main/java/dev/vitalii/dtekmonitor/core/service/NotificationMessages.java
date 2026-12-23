package dev.vitalii.dtekmonitor.core.service;

import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.support.ResourceBundleMessageSource;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Component
public class NotificationMessages {

    private static final Pattern PLACEHOLDER_PATTERN = Pattern.compile("\\{([a-zA-Z0-9._-]+)}");

    private final ResourceBundleMessageSource messageSource;
    private final Locale defaultLocale;


    public NotificationMessages(@Value("${dtek.notifications.locale:uk}") String defaultLocale) {
        this.defaultLocale = Locale.forLanguageTag(defaultLocale);
        this.messageSource = new ResourceBundleMessageSource();
        this.messageSource.setBasename("i18n/notifications");
        this.messageSource.setDefaultEncoding(StandardCharsets.UTF_8.name());
        this.messageSource.setFallbackToSystemLocale(false);
        this.messageSource.setDefaultLocale(Locale.of("uk", "UA"));
    }

    public Locale defaultLocale() {
        return defaultLocale;
    }

    public String render(Key key, Locale locale) {
        return messageSource.getMessage(key.value(), null, locale);
    }

    public String render(Key key, Locale locale, Map<Param, String> values) {
        final String template = render(key, locale);

        if (values.isEmpty()) {
            return template;
        }

        final Matcher matcher = PLACEHOLDER_PATTERN.matcher(template);
        final StringBuilder result = new StringBuilder(template.length());

        while (matcher.find()) {
            final Param param = Param.fromPlaceholder(matcher.group(1));
            final String replacement = param != null ? values.get(param) : null;

            if (replacement != null) {
                matcher.appendReplacement(result, Matcher.quoteReplacement(replacement));
            }
        }

        matcher.appendTail(result);

        return result.toString();
    }

    public enum Key {
        OUTAGE_DETECTED_TITLE("outage.detected.title"),
        OUTAGE_UPDATED_TITLE("outage.updated.title"),
        OUTAGE_CLEARED_TITLE("outage.cleared.title"),
        OUTAGE_CLEARED_BODY("outage.cleared.body"),
        OUTAGE_DETECTED_FALLBACK("outage.detected.fallback"),
        OUTAGE_UPDATED_FALLBACK("outage.updated.fallback"),
        OUTAGE_STARTED("outage.started"),
        OUTAGE_ESTIMATED_END("outage.estimated-end"),
        OUTAGE_ESTIMATED_END_CHANGED("outage.estimated-end.changed"),
        OUTAGE_ESTIMATED_END_UNKNOWN("outage.estimated-end.unknown"),

        SCHEDULE_TITLE_SINGLE("schedule.title.single"),
        SCHEDULE_TITLE_MULTIPLE("schedule.title.multiple"),
        SCHEDULE_GROUP_HEADER("schedule.group.header"),
        SCHEDULE_DAY_HEADER("schedule.day.header"),
        SCHEDULE_DAY_LINE("schedule.day.line"),
        SCHEDULE_INTERVAL("schedule.interval"),
        SCHEDULE_INTERVAL_POSSIBLE("schedule.interval.possible"),
        SCHEDULE_DAY_NO_OUTAGES("schedule.day.no-outages"),
        SCHEDULE_DAY_UNAVAILABLE("schedule.day.unavailable"),
        SCHEDULE_PUBLISHED_TITLE_SINGLE("schedule.published.title.single"),
        SCHEDULE_PUBLISHED_TITLE_MULTIPLE("schedule.published.title.multiple"),

        TELEGRAM_START_USAGE("telegram.start.usage"),
        TELEGRAM_LINK_SUCCESS("telegram.link.success"),
        TELEGRAM_LINK_INVALID("telegram.link.invalid")
        ;

        private final String value;

        Key(String value) {
            this.value = value;
        }

        public String value() {
            return value;
        }
    }

    public enum Param {
        ADDRESS("address"),
        TIME("time"),
        CURRENT("current"),
        PREVIOUS("previous"),
        GROUP("group"),
        DATE("date"),
        LINE("line"),
        START("start"),
        END("end");

        private static final Map<String, Param> BY_VALUE = Arrays.stream(values())
                .collect(Collectors.toUnmodifiableMap(Param::value, Function.identity()));

        private final String value;

        Param(String value) {
            this.value = value;
        }

        public String value() {
            return value;
        }

        @Nullable
        private static Param fromPlaceholder(String placeholder) {
            return BY_VALUE.get(placeholder);
        }
    }
}
