package com.blockpilot.server.http;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OutboundHttpTest {

    private static final Duration VALID = Duration.ofSeconds(1);

    @ParameterizedTest
    @ValueSource(longs = {0, -1})
    void clientBuilder_rejectsTimeoutsThatWouldNeverGiveUp(long seconds) {
        Duration invalid = Duration.ofSeconds(seconds);

        assertThatThrownBy(() -> OutboundHttp.clientBuilder(invalid, VALID))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("longer than zero");
        assertThatThrownBy(() -> OutboundHttp.clientBuilder(VALID, invalid))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("longer than zero");
    }
}
