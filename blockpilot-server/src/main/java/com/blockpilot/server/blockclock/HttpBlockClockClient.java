package com.blockpilot.server.blockclock;

import org.springframework.http.HttpStatus;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class HttpBlockClockClient implements BlockClockClient {

    private static final Pattern WAIT_SECONDS = Pattern.compile("(\\d+(?:\\.\\d+)?)\\s*seconds?", Pattern.CASE_INSENSITIVE);

    private final RestClient restClient;

    public HttpBlockClockClient(RestClient restClient) {
        this.restClient = restClient;
    }

    @Override
    public void setColor(String rgbHex) {
        send("/api/lights/{color}", rgbHex);
    }

    @Override
    public void showText(String text) {
        send("/api/show/text/{text}", text);
    }

    private void send(String uriTemplate, String value) {
        restClient.get()
            .uri(uriTemplate, value)
            .retrieve()
            .onStatus(status -> status.isSameCodeAs(HttpStatus.TOO_MANY_REQUESTS), (request, response) -> {
                throw new BlockClockBusyException(retryAfter(response));
            })
            .toBodilessEntity();
    }

    /**
     * The device sends no Retry-After header; the wait is only in its body,
     * e.g. {"error": "Please wait 50.4 seconds"}. Rounded up to whole seconds.
     */
    private static Duration retryAfter(ClientHttpResponse response) throws IOException {
        String body = new String(response.getBody().readAllBytes(), StandardCharsets.UTF_8);
        Matcher wait = WAIT_SECONDS.matcher(body);
        if (!wait.find()) {
            return null;
        }
        return Duration.ofSeconds((long) Math.ceil(Double.parseDouble(wait.group(1))));
    }
}
