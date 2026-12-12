package dev.vitalii.dtekmonitor.integration.dtek;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "playwright")
record BrowserProperties(
        String browserUrl,
        String requestUrl,
        String userAgent,
        Headers headers,
        Page page
) {
    record Headers(
            String accept,
            String contentType
    ) {
    }

    record Page(Locator locator) {
    }

    record Locator(String value, String attribute) {
    }
}
