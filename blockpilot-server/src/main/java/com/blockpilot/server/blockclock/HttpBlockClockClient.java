package com.blockpilot.server.blockclock;

import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.core5.http.ClassicHttpResponse;
import org.apache.hc.core5.http.HttpHost;
import org.apache.hc.core5.http.HttpStatus;
import org.apache.hc.core5.http.ParseException;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import org.apache.hc.core5.http.message.BasicClassicHttpRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Talks to the BlockClock with Apache HttpClient's string-based requests rather than
 * Spring's RestClient: java.net.URI can't hold a raw space, and the device needs one.
 */
@Component
public class HttpBlockClockClient implements BlockClockClient {

    private static final Logger log = LoggerFactory.getLogger(HttpBlockClockClient.class);
    // The pair label is drawn over the first character of the text, so it gets a throwaway one.
    private static final String PAIR_PLACEHOLDER = "_";
    private static final Pattern WAIT_SECONDS = Pattern.compile("(\\d+(?:\\.\\d+)?)\\s*seconds?", Pattern.CASE_INSENSITIVE);

    private final CloseableHttpClient httpClient;
    private final HttpHost device;

    public HttpBlockClockClient(CloseableHttpClient blockClockHttpClient,
                                @Value("${blockclock.base-url}") String baseUrl) {
        this.httpClient = blockClockHttpClient;
        this.device = toHost(baseUrl);
    }

    @Override
    public void setColor(String rgbHex) {
        if (!DisplayText.isSupported(rgbHex)) {
            throw new IllegalArgumentException("Unsupported color: " + rgbHex);
        }
        get("/api/lights/" + rgbHex);
    }

    @Override
    public FlashResult flashLights() {
        return FlashResult.fromBody(get("/api/lights/flash"));
    }

    @Override
    public void showText(DisplayText text, Decoration decoration) {
        text.requireFits(decoration);
        String shown = decoration.hasPair() ? PAIR_PLACEHOLDER + text.value() : text.value();
        get("/api/show/text/" + shown + decoration.queryString());
    }

    @Override
    public void showImage(ImagePlacement placement) {
        get("/api/image/" + placement.position().index() + "/" + placement.image().apiName());
    }

    @Override
    public void showOverUnder(OverUnderText text) {
        get("/api/ou_text/" + text.position().index() + "/" + text.over() + "/" + text.under());
    }

    @Override
    public void reboot() {
        get("/api/action/reboot");
    }

    @Override
    public void powerDown() {
        get("/api/action/powerdown");
    }

    @Override
    public void pauseUpdates() {
        get("/api/action/pause");
    }

    @Override
    public void resumeUpdates() {
        get("/api/action/update");
    }

    @Override
    public void setUpdateRate(UpdateRate rate) {
        get("/api/action/update?rate=" + rate.minutes());
    }

    private String get(String path) {
        if (device == null) {
            throw new IllegalStateException("blockclock.base-url is not set");
        }
        try {
            return httpClient.execute(device, new BasicClassicHttpRequest("GET", device, path), response -> {
                String body = body(response);
                log.debug("GET \"{}\" -> {} {}", path, response.getCode(), body);
                checkStatus(response.getCode(), body, path);
                return body;
            });
        } catch (IOException e) {
            throw new BlockClockException("Could not reach the BlockClock at " + device.toURI(), e);
        }
    }

    private static void checkStatus(int status, String body, String path) {
        if (status == HttpStatus.SC_TOO_MANY_REQUESTS) {
            throw new BlockClockBusyException(retryAfter(body));
        }
        if (status >= HttpStatus.SC_REDIRECTION) {
            throw new BlockClockException("BlockClock responded " + status + " to " + path + ": " + body);
        }
    }

    private static String body(ClassicHttpResponse response) throws IOException {
        try {
            return response.getEntity() == null ? "" : EntityUtils.toString(response.getEntity(), StandardCharsets.UTF_8);
        } catch (ParseException e) {
            return "";
        }
    }

    /**
     * The device sends no Retry-After header; the wait is only in its body,
     * e.g. {"error": "Please wait 50.4 seconds"}. Rounded up to whole seconds.
     */
    private static Duration retryAfter(String body) {
        Matcher wait = WAIT_SECONDS.matcher(body);
        if (!wait.find()) {
            return null;
        }
        return Duration.ofSeconds((long) Math.ceil(Double.parseDouble(wait.group(1))));
    }

    private static HttpHost toHost(String baseUrl) {
        if (baseUrl == null || baseUrl.isBlank()) {
            return null;
        }
        URI uri = URI.create(baseUrl.trim());
        if (uri.getScheme() == null || uri.getHost() == null) {
            throw new IllegalArgumentException(
                "blockclock.base-url must be a full URL such as http://192.168.1.2, but was: " + baseUrl);
        }
        return new HttpHost(uri.getScheme(), uri.getHost(), uri.getPort());
    }
}
