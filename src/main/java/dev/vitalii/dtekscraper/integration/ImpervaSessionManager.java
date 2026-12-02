package dev.vitalii.dtekscraper.integration;

import com.microsoft.playwright.*;
import com.microsoft.playwright.options.RequestOptions;
import com.microsoft.playwright.options.WaitForSelectorState;
import dev.vitalii.dtekscraper.integration.exception.DtekException;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Component;

@Log4j2
@RequiredArgsConstructor
@Component
class ImpervaSessionManager {

    private final BrowserProperties properties;
    private final ObjectProvider<BrowserContext> contextProvider;

    record ImpervaSession(
            BrowserContext context,
            String csrfToken
    ) {
        APIResponse post(String url, RequestOptions options) {
            return context.request().post(url, options);
        }
    }

    private ImpervaSession currentSession;


    private void cleanup() {
        if (currentSession != null) {
            closeQuietly(currentSession.context());
            currentSession = null;
        }
    }

    synchronized ImpervaSession refreshSession() {
        log.info("Refreshing Imperva session...");

        cleanup();  // CRITICAL FOR UPTIME: Close the old browser context (if open) to prevent severe memory leaks
        initSession();

        return currentSession;
    }

    private void closeQuietly(BrowserContext context) {
        try {
            context.close();
        } catch (PlaywrightException e) {
            if (e.getMessage() != null && e.getMessage().contains("Target page, context or browser has been closed")) {
                log.debug("Context was already closed.");
            } else {
                log.warn("Non-critical error while closing Imperva context: {}", e.getMessage());
            }
        }
    }

    synchronized ImpervaSession getCurrentSession() {
        if (currentSession == null) {
            log.info("Establishing Imperva session...");

            initSession();
        }
        return currentSession;
    }

    private void initSession() {
        final BrowserContext freshContext = contextProvider.getObject();

        try {
            final String freshToken = acquireCsrfToken(freshContext, properties);

            currentSession = new ImpervaSession(freshContext, freshToken);

            log.info("Imperva session active.");
        } catch (RuntimeException e) {
            closeQuietly(freshContext);
            throw e;
        }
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
}
