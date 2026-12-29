package com.blockpilot.server.blockclock;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OverUnderTextTest {

    @Test
    void allowsAnEmptyPart() {
        var cents = new OverUnderText(new CellPosition(6), ".90", null);

        assertThat(cents.over()).isEqualTo(".90");
        assertThat(cents.under()).isEmpty();
    }

    @Test
    void rejectsAPositionOffTheDisplayOrMissing() {
        assertThatThrownBy(() -> new OverUnderText(new CellPosition(7), ".90", "")).isInstanceOf(InvalidCellPositionException.class)
            .hasMessage("Position must be between 0 and 6");
        assertThatThrownBy(() -> new OverUnderText(null, ".90", "")).isInstanceOf(InvalidCellPositionException.class);
    }

    @Test
    void rejectsBlankText() {
        assertThatThrownBy(() -> new OverUnderText(new CellPosition(6), "", "")).isInstanceOf(InvalidDisplayTextException.class);
    }

    @Test
    void rejectsTextTooLongOrUnsafeForTheUrl() {
        assertThatThrownBy(() -> new OverUnderText(new CellPosition(0), "TOOLONG", "")).isInstanceOf(InvalidDisplayTextException.class);
        assertThatThrownBy(() -> new OverUnderText(new CellPosition(0), "A/B", "")).isInstanceOf(InvalidDisplayTextException.class);
    }
}
