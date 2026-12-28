package com.blockpilot.server.blockclock;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OverUnderTextTest {

    @Test
    void allowsAnEmptyPart() {
        var cents = new OverUnderText(6, ".90", null);

        assertThat(cents.over()).isEqualTo(".90");
        assertThat(cents.under()).isEmpty();
    }

    @Test
    void rejectsPositionsOffTheDisplay() {
        assertThatThrownBy(() -> new OverUnderText(7, ".90", "")).isInstanceOf(InvalidDisplayTextException.class)
            .hasMessage("Position must be between 0 and 6");
        assertThatThrownBy(() -> new OverUnderText(-1, ".90", "")).isInstanceOf(InvalidDisplayTextException.class);
    }

    @Test
    void rejectsBlankText() {
        assertThatThrownBy(() -> new OverUnderText(6, "", "")).isInstanceOf(InvalidDisplayTextException.class);
    }

    @Test
    void rejectsTextTooLongOrUnsafeForTheUrl() {
        assertThatThrownBy(() -> new OverUnderText(0, "TOOLONG", "")).isInstanceOf(InvalidDisplayTextException.class);
        assertThatThrownBy(() -> new OverUnderText(0, "A/B", "")).isInstanceOf(InvalidDisplayTextException.class);
    }
}
