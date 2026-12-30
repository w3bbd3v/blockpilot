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

    @Test
    void cells_drawAPeriodInTheCellBeforeIt() {
        assertThat(new DisplayText("A pear").cells()).isEqualTo(6);
        assertThat(new DisplayText("$157.05").cells()).isEqualTo(6);
        assertThat(new DisplayText("1234.567").cells()).isEqualTo(7);
        assertThat(new DisplayText(".5").cells()).isEqualTo(2);
        assertThat(new DisplayText("1..2").cells()).isEqualTo(3);
    }

    @Test
    void rejectsTextLongerThanTheDisplay() {
        assertThatThrownBy(() -> new DisplayText("HODL HODL"))
            .isInstanceOf(InvalidDisplayTextException.class)
            .hasMessage("Text must fit the BlockClock's 7 cells");
    }

    @Test
    void requireFits_leavesOneCellForTheLabel() {
        var label = Decoration.pair("MOCK", "USD");

        assertThat(new DisplayText("$157.05").requireFits(label)).isEqualTo(new DisplayText("$157.05"));
        assertThatThrownBy(() -> new DisplayText("1234567").requireFits(label))
            .isInstanceOf(InvalidDisplayTextException.class)
            .hasMessage("Text must fit the 6 cells left beside the label");
    }

    @Test
    void requireFits_usesEveryCellWithoutALabel() {
        assertThat(new DisplayText("1234567").requireFits(Decoration.NONE)).isEqualTo(new DisplayText("1234567"));
    }
}
