package com.gyarsilalsolanki011.tomato_live.scheduler;

import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

@Component
@Slf4j
public class RenderKeepAliveScheduler {

    @Value("${render.keep-alive.url}")
    private String renderUrl;

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    @Scheduled(
            fixedRateString = "${render.keep-alive.interval-ms:600000}",
            initialDelayString = "${render.keep-alive.initial-delay-ms:60000}"
    )
    public void pingRenderService() {

        try {

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(renderUrl))
                    .timeout(Duration.ofSeconds(15))
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );

            if (response.statusCode() >= 200 &&
                    response.statusCode() < 300) {

                log.info("Render service ping successful. Status: {}",
                        response.statusCode());

            } else {

                log.warn("Render service ping failed. Status: {}",
                        response.statusCode());
            }

        } catch (Exception exception) {

            log.error("Unable to ping Render service: {}",
                    exception.getMessage());
        }
    }
}