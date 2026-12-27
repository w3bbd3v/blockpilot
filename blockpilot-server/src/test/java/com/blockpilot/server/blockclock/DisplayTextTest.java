package com.blockpilot.server.blockclock;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DisplayTextTest {

    @ParameterizedTest
    @ValueSource(strings = {"A pear", "HODL", "1,234.5", "100%", "$42", "a+b_c"})
    void acceptsPrintableAscii(String text) {
        assertThat(new DisplayText(text).value()).isEqualTo(text);
    }

    @ParameterizedTest
    @ValueSource(strings = {"A/B", "what?", "#1", "line\nbreak", "tab\there", "café", "€5"})
    void rejectsCharactersThatAreUnsafeToSendRaw(String text) {
        assertThatThrownBy(() -> new DisplayText(text))
            .isInstanceOf(InvalidDisplayTextException.class)
            .hasMessageContaining("/ ? and #");
    }

    @Test
    void rejectsBlankOrMissingText() {
        assertThatThrownBy(() -> new DisplayText("  ")).isInstanceOf(InvalidDisplayTextException.class)
            .hasMessage("Text must not be blank");
        assertThatThrownBy(() -> new DisplayText(null)).isInstanceOf(InvalidDisplayTextException.class);
    }

    @Test
    void isSupported_checksCharactersWithoutRequiringText() {
        assertThat(DisplayText.isSupported("$")).isTrue();
        assertThat(DisplayText.isSupported("/")).isFalse();
    }
}
