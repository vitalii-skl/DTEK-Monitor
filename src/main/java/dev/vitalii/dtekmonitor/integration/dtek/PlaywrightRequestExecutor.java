package dev.vitalii.dtekmonitor.integration.dtek;

import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.PlaywrightException;
import com.microsoft.playwright.options.FormData;
import com.microsoft.playwright.options.RequestOptions;
import dev.vitalii.dtekmonitor.integration.dtek.ImpervaSessionManager.ImpervaSession;
import dev.vitalii.dtekmonitor.integration.dtek.exception.DtekException;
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


    String execute(FormData formData) {
        return playwrightWorker.execute(
                () -> executeRequest(formData),
                REQUEST_TIMEOUT_SECONDS
        );
    }

    private String executeRequest(FormData formData) {
        final APIResponse response = executeWithRetry(formData);

        if (!response.ok()) {
            throw new DtekException(response.status(), response.text());
        }

        return isJsonResponse(response) ? response.text() : "{}";
    }

    private APIResponse executeWithRetry(FormData formData) {
        final APIResponse response = postRequest(sessionManager.getCurrentSession(), formData);

        if (isSessionFresh(response)) {
            return response;
        }

        log.info("Session expired (403). Forcing refresh...");

        return postRequest(sessionManager.refreshSession(), formData);
    }

    private boolean isJsonResponse(APIResponse response) {
        final String contentType = response.headers().get("content-type");

        return contentType != null
                && contentType.startsWith("application/json");
    }

    private boolean isSessionFresh(APIResponse response) {
        return response.status() != 403;
    }

    private APIResponse postRequest(ImpervaSession session, FormData formData) {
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
