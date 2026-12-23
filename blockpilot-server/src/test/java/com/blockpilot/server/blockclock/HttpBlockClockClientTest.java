package com.blockpilot.server.blockclock;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestClient;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class HttpBlockClockClientTest {

    private MockRestServiceServer server;
    private HttpBlockClockClient client;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder();
        server = MockRestServiceServer.bindTo(builder).build();
        client = new HttpBlockClockClient(builder.baseUrl("http://test-device").build());
    }

    @Test
    void setColor_sendsGetRequestToLightsEndpoint() {
        String color = "FF0000";

        server.expect(requestTo("http://test-device/api/lights/" + color))
            .andExpect(method(HttpMethod.GET))
            .andRespond(withSuccess());

        client.setColor(color);

        server.verify();
    }

    @Test
    void showText_sendsGetRequestToShowTextEndpoint() {
        String text = "45000";

        server.expect(requestTo("http://test-device/api/show/text/" + text))
            .andExpect(method(HttpMethod.GET))
            .andRespond(withSuccess());

        client.showText(text);

        server.verify();
    }

    @Test
    void showText_whenRateLimited_throwsBusyWithWaitParsedFromBodyRoundedUp() {
        server.expect(requestTo("http://test-device/api/show/text/HODL"))
            .andRespond(withStatus(HttpStatus.TOO_MANY_REQUESTS).body("{\"error\": \"Please wait 50.4 seconds\"}\n"));

        assertThatThrownBy(() -> client.showText("HODL"))
            .isInstanceOfSatisfying(BlockClockBusyException.class,
                e -> assertThat(e.retryAfter()).contains(Duration.ofSeconds(51)));
    }

    @Test
    void setColor_whenRateLimited_throwsBusyWithWaitParsedFromBody() {
        server.expect(requestTo("http://test-device/api/lights/FF0000"))
            .andRespond(withStatus(HttpStatus.TOO_MANY_REQUESTS).body("{\"error\": \"Please wait 53.4 seconds\"}"));

        assertThatThrownBy(() -> client.setColor("FF0000"))
            .isInstanceOfSatisfying(BlockClockBusyException.class,
                e -> assertThat(e.retryAfter()).contains(Duration.ofSeconds(54)));
    }

    @Test
    void showText_whenRateLimitedWithoutWait_throwsBusyWithNoRetryAfter() {
        server.expect(requestTo("http://test-device/api/show/text/HODL"))
            .andRespond(withStatus(HttpStatus.TOO_MANY_REQUESTS));

        assertThatThrownBy(() -> client.showText("HODL"))
            .isInstanceOfSatisfying(BlockClockBusyException.class,
                e -> assertThat(e.retryAfter()).isEmpty());
    }

    @Test
    void showText_whenDeviceFails_keepsServerError() {
        server.expect(requestTo("http://test-device/api/show/text/HODL"))
            .andRespond(withServerError());

        assertThatThrownBy(() -> client.showText("HODL"))
            .isInstanceOf(HttpServerErrorException.class);
    }
}
