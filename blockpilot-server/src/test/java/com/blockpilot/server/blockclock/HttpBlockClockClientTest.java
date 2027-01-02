package com.blockpilot.server.blockclock;

import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;

class HttpBlockClockClientTest {

    private static final Duration TIMEOUT = Duration.ofSeconds(5);

    private FakeBlockClock device;
    private CloseableHttpClient httpClient;

    @AfterEach
    void tearDown() throws IOException {
        if (httpClient != null) {
            httpClient.close();
        }
        if (device != null) {
            device.close();
        }
    }

    private static CloseableHttpClient httpClient(String password, Duration responseTimeout) {
        return new BlockClockConfig().blockClockHttpClient(password, TIMEOUT, responseTimeout);
    }

    private HttpBlockClockClient clientFor(String devicePassword, String clientPassword) throws IOException {
        device = new FakeBlockClock(devicePassword);
        httpClient = httpClient(clientPassword, TIMEOUT);
        return new HttpBlockClockClient(httpClient, device.baseUrl());
    }

    @Test
    void setColor_sendsGetRequestToLightsEndpoint() throws IOException {
        clientFor(null, "").execute(new SetColor("FF0000"));

        assertThat(device.requestLines()).containsExactly("GET /api/lights/FF0000 HTTP/1.1");
    }

    @Test
    void showText_sendsSpacesUnencodedBecauseTheDeviceShowsPathsLiterally() throws IOException {
        clientFor(null, "").execute(new ShowText(new DisplayText("A pear")));

        assertThat(device.requestLines()).containsExactly("GET /api/show/text/A pear HTTP/1.1");
    }

    @Test
    void showText_signsInWithDigestWhenPasswordIsSet() throws IOException {
        clientFor("secret", "secret").execute(new ShowText(new DisplayText("A pear")));

        assertThat(device.requestLines()).containsExactly("GET /api/show/text/A pear HTTP/1.1");
    }

    @Test
    void showText_withWrongPassword_throwsBlockClockException() throws IOException {
        HttpBlockClockClient client = clientFor("secret", "wrong");

        assertThatThrownBy(() -> client.execute(new ShowText(new DisplayText("HODL"))))
            .isInstanceOf(BlockClockException.class)
            .hasMessageContaining("401");
    }

    @Test
    void showText_whenRateLimited_throwsBusyWithWaitParsedFromBodyRoundedUp() throws IOException {
        HttpBlockClockClient client = clientFor(null, "");
        device.respondWith(429, "{\"error\": \"Please wait 53.4 seconds\"}");

        assertThatThrownBy(() -> client.execute(new ShowText(new DisplayText("HODL"))))
            .isInstanceOfSatisfying(BlockClockBusyException.class,
                e -> assertThat(e.retryAfter()).contains(Duration.ofSeconds(54)));
        assertThat(device.requestLines()).hasSize(1);
    }

    @Test
    void showText_whenRateLimitedWithoutWait_throwsBusyWithNoRetryAfter() throws IOException {
        HttpBlockClockClient client = clientFor(null, "");
        device.respondWith(429, "");

        assertThatThrownBy(() -> client.execute(new ShowText(new DisplayText("HODL"))))
            .isInstanceOfSatisfying(BlockClockBusyException.class, e -> assertThat(e.retryAfter()).isEmpty());
    }

    @Test
    void showText_whenDeviceFails_throwsBlockClockException() throws IOException {
        HttpBlockClockClient client = clientFor(null, "");
        device.respondWith(500, "{\"error\": \"boom\"}");

        assertThatThrownBy(() -> client.execute(new ShowText(new DisplayText("HODL"))))
            .isInstanceOf(BlockClockException.class)
            .isNotInstanceOf(BlockClockBusyException.class)
            .hasMessageContaining("500");
    }

    @Test
    void getStatus_whenTheDeviceNeverAnswers_givesUpAndSaysSo() throws IOException {
        try (ServerSocket silentDevice = new ServerSocket(0, 1, InetAddress.getLoopbackAddress())) {
            httpClient = httpClient("", Duration.ofMillis(200));
            var client = new HttpBlockClockClient(httpClient, "http://127.0.0.1:" + silentDevice.getLocalPort());

            assertTimeoutPreemptively(Duration.ofSeconds(5), () ->
                assertThatThrownBy(() -> client.execute(new GetStatus()))
                    .isInstanceOf(BlockClockException.class)
                    .hasMessageContaining("Could not reach the BlockClock"));
        }
    }

    @Test
    void showText_addsDecorationAsQueryString() throws IOException {
        clientFor(null, "").execute(new ShowText(new DisplayText("A pear"), Decoration.pair("FRT", null)));

        assertThat(device.requestLines()).containsExactly("GET /api/show/text/_A pear?pair=FRT HTTP/1.1");
    }

    @Test
    void showText_withPair_givesTheLabelAThrowawayFirstCharacter() throws IOException {
        clientFor(null, "").execute(new ShowText(new DisplayText("157.05"), Decoration.pair("MOCK", "USD")));

        assertThat(device.requestLines()).containsExactly("GET /api/show/text/_157.05?pair=MOCK/USD HTTP/1.1");
    }

    @Test
    void setColor_rejectsValuesThatWouldChangeTheUrl() throws IOException {
        HttpBlockClockClient client = clientFor(null, "");

        assertThatThrownBy(() -> client.execute(new SetColor("FF/00"))).isInstanceOf(IllegalArgumentException.class);
        assertThat(device.requestLines()).isEmpty();
    }

    @Test
    void constructor_rejectsBaseUrlWithoutScheme() {
        assertThatThrownBy(() -> new HttpBlockClockClient(httpClient("", TIMEOUT), "192.168.1.2"))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("http://");
    }

    @Test
    void showText_withoutBaseUrl_explainsWhatIsMissing() {
        var client = new HttpBlockClockClient(httpClient("", TIMEOUT), "");

        assertThatThrownBy(() -> client.execute(new ShowText(new DisplayText("HODL"))))
            .isInstanceOf(IllegalStateException.class)
            .hasMessageContaining("blockclock.base-url");
    }

    @Test
    void showText_rejectsTextThatDoesNotFitBesideTheLabel() throws IOException {
        HttpBlockClockClient client = clientFor(null, "");

        assertThatThrownBy(() -> client.execute(new ShowText(new DisplayText("1234567"), Decoration.pair("MOCK", "USD"))))
            .isInstanceOf(InvalidDisplayTextException.class);
        assertThat(device.requestLines()).isEmpty();
    }

    @Test
    void reboot_sendsGetRequestToRebootAction() throws IOException {
        clientFor(null, "").execute(new Reboot());

        assertThat(device.requestLines()).containsExactly("GET /api/action/reboot HTTP/1.1");
    }

    @Test
    void pauseUpdates_sendsGetRequestToPauseAction() throws IOException {
        clientFor(null, "").execute(new PauseUpdates());

        assertThat(device.requestLines()).containsExactly("GET /api/action/pause HTTP/1.1");
    }

    @Test
    void resumeUpdates_sendsTheUpdateActionWithoutARate() throws IOException {
        clientFor(null, "").execute(new ResumeUpdates());

        assertThat(device.requestLines()).containsExactly("GET /api/action/update HTTP/1.1");
    }

    @Test
    void setUpdateRate_sendsTheRateToTheUpdateAction() throws IOException {
        clientFor(null, "").execute(new SetUpdateRate(new UpdateRate(60)));

        assertThat(device.requestLines()).containsExactly("GET /api/action/update?rate=60 HTTP/1.1");
    }

    @Test
    void powerDown_sendsGetRequestToPowerdownAction() throws IOException {
        clientFor(null, "").execute(new PowerDown());

        assertThat(device.requestLines()).containsExactly("GET /api/action/powerdown HTTP/1.1");
    }

    @Test
    void flashLights_whenTheLightsFlash_reportsFlashed() throws IOException {
        HttpBlockClockClient client = clientFor(null, "");
        device.respondWith(200, "{\"status\": \"Flashed some lights\"}");

        assertThat(client.execute(new FlashLights())).isEqualTo(FlashResult.FLASHED);
        assertThat(device.requestLines()).containsExactly("GET /api/lights/flash HTTP/1.1");
    }

    @Test
    void flashLights_whenFlashingIsOffOnTheBlockClock_reportsDisabled() throws IOException {
        HttpBlockClockClient client = clientFor(null, "");
        device.respondWith(200, "{\"status\": \"Flashing disabled\"}");

        assertThat(client.execute(new FlashLights())).isEqualTo(FlashResult.DISABLED);
    }

    @Test
    void showImage_sendsThePositionAndImageName() throws IOException {
        clientFor(null, "").execute(new ShowImage(new ImagePlacement(new CellPosition(5), BlockClockImage.OD_WORDMARK)));

        assertThat(device.requestLines()).containsExactly("GET /api/image/5/od_wordmark HTTP/1.1");
    }

    @Test
    void showOverUnder_sendsAnEmptyUnderPartAsATrailingSlash() throws IOException {
        clientFor(null, "").execute(new ShowOverUnder(new OverUnderText(new CellPosition(6), ".90", "")));

        assertThat(device.requestLines()).containsExactly("GET /api/ou_text/6/.90/ HTTP/1.1");
    }

    @Test
    void getStatus_readsTheDevicesReply() throws IOException {
        HttpBlockClockClient client = clientFor("secret", "secret");
        device.respondWith(200, "{\"version\": \"1.2.3\", \"rendered\": {\"contents\": [\"/MOCK/USD\", \"$\", \"1\"]}}");

        BlockClockStatus status = client.execute(new GetStatus());

        assertThat(status.version()).isEqualTo("1.2.3");
        assertThat(status.cells()).containsExactly("/MOCK/USD", "$", "1");
        assertThat(device.requestLines()).containsExactly("GET /api/status HTTP/1.1");
    }
}
