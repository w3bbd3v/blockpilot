package com.blockpilot.server.blockclock;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DecorationTest {

    @Test
    void none_leavesAllSevenCellsAndAddsNoQuery() {
        assertThat(Decoration.NONE.freeCells()).isEqualTo(7);
        assertThat(Decoration.NONE.queryString()).isEmpty();
        assertThat(Decoration.NONE.hasPair()).isFalse();
    }

    @Test
    void pair_takesTheFirstCell() {
        var decoration = new Decoration("AAPL", "SHR");

        assertThat(decoration.freeCells()).isEqualTo(6);
        assertThat(decoration.queryString()).isEqualTo("?pair=AAPL/SHR");
        assertThat(decoration.hasPair()).isTrue();
    }

    @Test
    void topLabelAlone_showsASingleCode() {
        assertThat(new Decoration("AAPL", null).queryString()).isEqualTo("?pair=AAPL");
    }

    @Test
    void labelsAreTrimmedAndUpperCasedAndBlanksIgnored() {
        assertThat(new Decoration(" aapl ", "shr")).isEqualTo(new Decoration("AAPL", "SHR"));
        assertThat(new Decoration(" ", "")).isEqualTo(Decoration.NONE);
    }

    @Test
    void rejectsBottomLabelWithoutTopLabel() {
        assertThatThrownBy(() -> new Decoration(null, "SHR"))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("top label");
    }

    @ParameterizedTest
    @ValueSource(strings = {"STOCK", "A/B", "A B", "€"})
    void rejectsLabelsTheDeviceCannotDraw(String label) {
        assertThatThrownBy(() -> new Decoration(label, null)).isInstanceOf(IllegalArgumentException.class);
    }
}
