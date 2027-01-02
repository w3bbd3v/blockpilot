package com.blockpilot.server.datasource;

import com.blockpilot.server.http.OutboundHttp;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.time.Duration;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class RemoteValueReaderTest {

    private static final String REMOTE_URL = "https://api.example.com/price";

    private MockRestServiceServer remote;
    private RemoteValueReader reader;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder();
        remote = MockRestServiceServer.bindTo(builder).build();
        reader = new RemoteValueReader(builder.build(), new ObjectMapper());
    }

    @Test
    void read_returnsTheValueAtTheFieldPath() {
        respondWith("{\"bitcoin\":{\"usd\":\"45000\"}}");

        assertThat(reader.read(source("bitcoin.usd"))).isEqualTo("45000");
        remote.verify();
    }

    @Test
    void read_returnsNumbersInPlainNotation() {
        respondWith("{\"c\": 97123.456789}");

        assertThat(reader.read(source("c"))).isEqualTo("97123.456789");
    }

    @Test
    void read_returnsTextValues() {
        respondWith("{\"label\": \"A pear\"}");

        assertThat(reader.read(source("label"))).isEqualTo("A pear");
    }

    @Test
    void read_whenFieldIsMissing_throwsUnusableValue() {
        respondWith("{\"bitcoin\":{\"usd\":45000}}");

        assertThatThrownBy(() -> reader.read(source("bitcoin.eur")))
            .isInstanceOf(UnusableRemoteValueException.class)
            .hasMessageContaining("bitcoin.eur");
    }

    @Test
    void read_whenFieldIsAnObject_throwsUnusableValue() {
        respondWith("{\"bitcoin\":{\"usd\":45000}}");

        assertThatThrownBy(() -> reader.read(source("bitcoin"))).isInstanceOf(UnusableRemoteValueException.class);
    }

    @Test
    void read_whenRemoteFails_throwsRemoteSourceUnavailable() {
        remote.expect(requestTo(REMOTE_URL)).andRespond(withServerError());

        assertThatThrownBy(() -> reader.read(source("c"))).isInstanceOf(RemoteSourceUnavailableException.class);
    }

    @Test
    void read_whenResponseIsNotJson_throwsRemoteSourceUnavailable() {
        remote.expect(requestTo(REMOTE_URL)).andRespond(withSuccess("<html>oops</html>", MediaType.TEXT_HTML));

        assertThatThrownBy(() -> reader.read(source("c"))).isInstanceOf(RemoteSourceUnavailableException.class);
    }

    @Test
    void read_whenRemoteNeverAnswers_givesUpAndSaysSo() throws IOException {
        try (ServerSocket silentServer = new ServerSocket(0, 1, InetAddress.getLoopbackAddress())) {
            String url = "http://127.0.0.1:" + silentServer.getLocalPort();
            RemoteValueReader impatientReader =
                new RemoteValueReader(OutboundHttp.restClient(Duration.ofMillis(200)), new ObjectMapper());

            assertTimeoutPreemptively(Duration.ofSeconds(5), () ->
                assertThatThrownBy(() -> impatientReader.read(source(url, "c")))
                    .isInstanceOf(RemoteSourceUnavailableException.class)
                    .hasMessage("Mock took too long to respond"));
        }
    }

    private static DataSource source(String fieldPath) {
        return source(REMOTE_URL, fieldPath);
    }

    private static DataSource source(String url, String fieldPath) {
        return new DataSource(UUID.randomUUID(), "Mock", url, fieldPath, DisplayFormat.PLAIN);
    }

    private void respondWith(String json) {
        remote.expect(requestTo(REMOTE_URL))
            .andExpect(method(HttpMethod.GET))
            .andRespond(withSuccess(json, MediaType.APPLICATION_JSON));
    }
}
