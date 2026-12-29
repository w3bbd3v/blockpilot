package com.blockpilot.server.firmware;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

class FirmwareVersionTest {

    @Test
    void readsAVersion() {
        assertThat(FirmwareVersion.parse(" 1.2.3 ")).contains(new FirmwareVersion(1, 2, 3));
        assertThat(new FirmwareVersion(1, 2, 3)).hasToString("1.2.3");
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "1.2", "v1.2.3", "1.2.3-beta", "abc"})
    void ignoresAnythingElse(String text) {
        assertThat(FirmwareVersion.parse(text)).isEmpty();
    }

    @Test
    void ignoresAMissingVersion() {
        assertThat(FirmwareVersion.parse(null)).isEmpty();
    }

    @Test
    void comparesNumberByNumber() {
        assertThat(new FirmwareVersion(1, 2, 10)).isGreaterThan(new FirmwareVersion(1, 2, 9));
        assertThat(new FirmwareVersion(2, 0, 0)).isGreaterThan(new FirmwareVersion(1, 9, 9));
        assertThat(new FirmwareVersion(1, 2, 3)).isEqualByComparingTo(new FirmwareVersion(1, 2, 3));
    }
}
