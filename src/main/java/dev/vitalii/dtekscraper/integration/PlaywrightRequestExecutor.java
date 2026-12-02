package dev.vitalii.dtekscraper.integration;

import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.PlaywrightException;
import com.microsoft.playwright.options.FormData;
import com.microsoft.playwright.options.RequestOptions;
import dev.vitalii.dtekscraper.integration.exception.DtekException;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;

@Log4j2
@RequiredArgsConstructor
@Service
class PlaywrightRequestExecutor {

    private static final long REQUEST_TIMEOUT_SECONDS = 45;

    private final BrowserProperties properties;
    private final ImpervaSessionManager sessionManager;
    private final PlaywrightWorker playwrightWorker;


    String executeRequest(FormData formData) {
        return playwrightWorker.execute(() -> executeWithRetry(formData), REQUEST_TIMEOUT_SECONDS);
    }

    String executeWithRetry(FormData formData) {
        final ImpervaSessionManager.ImpervaSession session = sessionManager.getCurrentSession();

        APIResponse response = request(session, formData);

        // If the session expired (403 Forbidden), refresh it and retry exactly once
        if (response.status() == 403) {
            log.info("Session expired (403). Forcing refresh...");

            final ImpervaSessionManager.ImpervaSession refreshedSession = sessionManager.refreshSession();

            // Retry
            response = request(refreshedSession, formData);
        }

        if (!response.ok()) {
            throw new DtekException(response.status(), response.text());
        }

        final String contentType = response.headers().get("content-type");
        if (contentType == null || !contentType.startsWith("application/json")) {
            return "{}";
        }

        return response.text();
    }

    // Extracted the actual HTTP call to keep the retry logic clean
    APIResponse request(ImpervaSessionManager.ImpervaSession session, FormData formData) {
        try {
            return session.post(
                    properties.requestUrl(),
                    RequestOptions.create()
                            .setHeader("Accept", properties.headers().accept())
                            .setHeader("Content-Type", properties.headers().contentType())
                            .setHeader("Referer", properties.browserUrl())
                            .setHeader("X-Requested-With", "XMLHttpRequest")
                            .setHeader("X-CSRF-Token", session.csrfToken())
                            .setForm(formData)
            );
        } catch (PlaywrightException e) {
            throw new DtekException("Failed to execute DTEK request", e);
        }
    }
}
