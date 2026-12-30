package com.blockpilot.server.blockclock;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

class UrlSafeTextTest {

    @ParameterizedTest
    @ValueSource(strings = {"", "$", "A pear", "FF0000", ".43", "1,234.5", "100%", "a+b_c"})
    void allowsPrintableAsciiThatKeepsThePathIntact(String text) {
        assertThat(UrlSafeText.isSafe(text)).isTrue();
    }

    @ParameterizedTest
    @ValueSource(strings = {"/", "what?", "#1", "line\nbreak", "tab\there", "café", "€5"})
    void refusesWhatWouldChangeOrBreakThePath(String text) {
        assertThat(UrlSafeText.isSafe(text)).isFalse();
    }
}
