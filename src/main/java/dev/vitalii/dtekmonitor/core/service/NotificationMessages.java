package dev.vitalii.dtekmonitor.core.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.support.ResourceBundleMessageSource;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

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

    public String render(String key, Locale locale) {
        return messageSource.getMessage(key, null, locale);
    }

    public String render(String key, Locale locale, Map<String, String> values) {
        final String template = render(key, locale);

        if (values.isEmpty()) {
            return template;
        }

        final Matcher matcher = PLACEHOLDER_PATTERN.matcher(template);
        final StringBuilder result = new StringBuilder(template.length());

        while (matcher.find()) {
            final String replacement = values.get(matcher.group(1));

            if (replacement != null) {
                matcher.appendReplacement(result, Matcher.quoteReplacement(replacement));
            }
        }

        matcher.appendTail(result);

        return result.toString();
    }
}
