package com.blockpilot.server.blockclock;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

class BlockClockTextTest {

    @ParameterizedTest
    @ValueSource(strings = {"A pear", "HODL", "1,234.5", "100%", "$42", "a+b_c", " "})
    void isSupported_acceptsPrintableAscii(String text) {
        assertThat(BlockClockText.isSupported(text)).isTrue();
    }

    @ParameterizedTest
    @ValueSource(strings = {"A/B", "what?", "#1", "line\nbreak", "tab\there", "café", "€5"})
    void isSupported_rejectsCharactersThatAreUnsafeToSendRaw(String text) {
        assertThat(BlockClockText.isSupported(text)).isFalse();
    }
}
