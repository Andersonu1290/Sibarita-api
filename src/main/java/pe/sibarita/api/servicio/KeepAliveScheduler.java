package pe.sibarita.api.servicio;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "sibarita.keep-alive.enabled", havingValue = "true")
public class KeepAliveScheduler {
    private static final Logger log = LoggerFactory.getLogger(KeepAliveScheduler.class);
    private static final String HEALTH_PATH = "/api/servicios";
    private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(10);

    private final URI targetUri;
    private final HttpClient httpClient;

    public KeepAliveScheduler(@Value("${RENDER_EXTERNAL_URL:}") String externalUrl) {
        if (externalUrl.isBlank()) {
            throw new IllegalStateException(
                    "RENDER_EXTERNAL_URL is required when KEEP_ALIVE_ENABLED=true");
        }

        String baseUrl = externalUrl.replaceAll("/+$", "");
        this.targetUri = URI.create(baseUrl + HEALTH_PATH);
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();
    }

    @Scheduled(fixedDelayString = "${sibarita.keep-alive.interval-ms:600000}",
            initialDelayString = "${sibarita.keep-alive.initial-delay-ms:60000}")
    public void ping() {
        HttpRequest request = HttpRequest.newBuilder(targetUri)
                .timeout(REQUEST_TIMEOUT)
                .GET()
                .build();

        try {
            HttpResponse<Void> response = httpClient.send(request, HttpResponse.BodyHandlers.discarding());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                log.error("Keep-alive request to {} returned HTTP {}", targetUri, response.statusCode());
            } else {
                log.debug("Keep-alive request to {} returned HTTP {}", targetUri, response.statusCode());
            }
        } catch (IOException e) {
            log.error("Keep-alive request to {} failed", targetUri, e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("Keep-alive request to {} was interrupted", targetUri, e);
        }
    }
}
