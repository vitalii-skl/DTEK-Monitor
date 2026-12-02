package dev.vitalii.dtekscraper.integration;

import com.microsoft.playwright.*;
import com.microsoft.playwright.options.RequestOptions;
import com.microsoft.playwright.options.WaitForSelectorState;
import dev.vitalii.dtekscraper.integration.exception.DtekException;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Component;

@Log4j2
@RequiredArgsConstructor
@Component
class ImpervaSessionManager {

    record ImpervaSession(
            BrowserContext context,
            String csrfToken
    ) {
        APIResponse post(String url, RequestOptions options) {
            return context.request().post(url, options);
        }
    }

    private final BrowserProperties properties;
    private final PlaywrightWorker playwrightWorker;

    private Playwright playwright;
    private Browser browser;
    private ImpervaSession currentSession;


    private void cleanupSession() {
        if (currentSession != null) {
            closeQuietly(currentSession.context(), "Imperva context");
            currentSession = null;
        }
    }

    ImpervaSession refreshSession() {
        log.info("Refreshing Imperva session...");

        cleanupSession();  // CRITICAL FOR UPTIME: Close the old browser context (if open) to prevent severe memory leaks
        initSession();

        return currentSession;
    }

    private void closeQuietly(AutoCloseable resource, String name) {
        if (resource == null) {
            return;
        }

        try {
            resource.close();
        } catch (Exception e) {
            if (e.getMessage() != null && e.getMessage().contains("Target page, context or browser has been closed")) {
                log.debug("{} was already closed.", name);
            } else {
                log.warn("Non-critical error while closing {}: {}", name, e.getMessage());
            }
        }
    }

    ImpervaSession getCurrentSession() {
        if (currentSession == null) {
            log.info("Establishing Imperva session...");

            initSession();
        }
        return currentSession;
    }

    private void initSession() {
        final BrowserContext freshContext;

        try {
            freshContext = ensureBrowser()
                    .newContext(
                            new Browser
                                    .NewContextOptions()
                                    .setUserAgent(properties.userAgent())
                    );
        } catch (PlaywrightException e) {
            throw new DtekException("Failed to initialize Playwright browser context", e);
        }

        try {
            final String freshToken = acquireCsrfToken(freshContext, properties);

            currentSession = new ImpervaSession(freshContext, freshToken);

            log.info("Imperva session active.");
        } catch (RuntimeException e) {
            closeQuietly(freshContext, "Imperva context");
            throw e;
        }
    }

    private Browser ensureBrowser() {
        if (playwright == null) {
            playwright = Playwright.create();
        }

        if (browser == null || !browser.isConnected()) {
            browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(true));
        }

        return browser;
    }

    private String acquireCsrfToken(BrowserContext context, BrowserProperties props) {
        try (final Page page = context.newPage()) {

            final Response navResponse = page.navigate(props.browserUrl());

            if (navResponse != null && navResponse.status() >= 500) {
                throw new DtekException(navResponse.status(), "DTEK unavailable during Imperva session initialization");
            }

            final Locator csrfLocator = page.locator(props.page().locator().value());

            csrfLocator.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.ATTACHED));

            final String token = csrfLocator.getAttribute(props.page().locator().attribute());

            log.info("CSRF Token acquired.");

            return token;
        } catch (PlaywrightException e) {
            throw new DtekException("Failed to acquire Imperva CSRF token", e);
        }
    }

    @PreDestroy
    void shutdown() {
        playwrightWorker.shutdownWithCleanup(() -> {
            cleanupSession();

            closeQuietly(browser, "browser");
            browser = null;

            closeQuietly(playwright, "Playwright");
            playwright = null;
        });
    }
}
