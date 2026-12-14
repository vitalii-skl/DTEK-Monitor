package dev.vitalii.dtekmonitor.integration.notification;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.net.http.HttpClient;
import java.time.Duration;

@Configuration
public class NotificationClientConfig {

    @Bean("ntfyRestClient")
    public RestClient ntfyRestClient() {
        return buildRestClient();
    }

    @Bean("telegramRestClient")
    public RestClient telegramRestClient() {
        return buildRestClient();
    }

    private static RestClient buildRestClient() {
        final HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();

        final JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(Duration.ofSeconds(10));

        return RestClient.builder()
                .requestFactory(requestFactory)
                .build();
    }
}
