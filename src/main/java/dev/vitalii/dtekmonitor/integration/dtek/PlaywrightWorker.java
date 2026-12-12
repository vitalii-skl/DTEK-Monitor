package dev.vitalii.dtekmonitor.integration.dtek;

import dev.vitalii.dtekmonitor.integration.dtek.exception.DtekException;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Component;

import java.util.concurrent.*;

@Log4j2
@Component
class PlaywrightWorker {

    private final ExecutorService executor = Executors.newSingleThreadExecutor(
            runnable -> new Thread(runnable, "playwright-worker")
    );

    <T> T execute(Callable<T> task, long timeoutSeconds) {
        final Future<T> future;

        try {
            future = executor.submit(task);
        } catch (RejectedExecutionException _) {
            throw new DtekException(503, "DTEK monitor is shutting down");
        }

        try {
            return future.get(timeoutSeconds, TimeUnit.SECONDS);
        } catch (TimeoutException _) {
            future.cancel(false);   // Cancel if still queued; don't interrupt Playwright IPC mid-call

            throw new DtekException(503, "DTEK monitor timed out after " + timeoutSeconds + "s");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();

            future.cancel(false);

            throw new DtekException("Interrupted while waiting for DTEK monitor", e);
        } catch (ExecutionException e) {
            final Throwable cause = e.getCause();

            if (cause instanceof DtekException dtekException) {
                throw dtekException;
            }

            if (cause instanceof RuntimeException runtimeException) {
                throw runtimeException;
            }

            throw new DtekException("Unexpected DTEK monitor error", cause);
        }
    }

    void shutdownWithCleanup(Runnable cleanupTask) {
        try {
            executor.submit(cleanupTask).get(10, TimeUnit.SECONDS);
        } catch (InterruptedException _) {
            Thread.currentThread().interrupt();
            log.warn("Interrupted while shutting down Playwright resources");
        } catch (Exception e) {
            log.warn("Error while shutting down Playwright resources: {}", e.getMessage());
        } finally {
            executor.shutdownNow();
        }
    }
}
