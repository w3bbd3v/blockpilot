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
        var decoration = new Decoration("MOCK", "SHR");

        assertThat(decoration.freeCells()).isEqualTo(6);
        assertThat(decoration.queryString()).isEqualTo("?pair=MOCK/SHR");
        assertThat(decoration.hasPair()).isTrue();
    }

    @Test
    void topLabelAlone_showsASingleCode() {
        assertThat(new Decoration("MOCK", null).queryString()).isEqualTo("?pair=MOCK");
    }

    @Test
    void labelsAreTrimmedAndUpperCasedAndBlanksIgnored() {
        assertThat(new Decoration(" mock ", "shr")).isEqualTo(new Decoration("MOCK", "SHR"));
        assertThat(new Decoration(" ", "")).isEqualTo(Decoration.NONE);
    }

    @Test
    void rejectsBottomLabelWithoutTopLabel() {
        assertThatThrownBy(() -> new Decoration(null, "SHR"))
            .isInstanceOf(InvalidDecorationException.class)
            .hasMessageContaining("top label");
    }

    @ParameterizedTest
    @ValueSource(strings = {"STOCK", "A/B", "A B", "€"})
    void rejectsLabelsTheDeviceCannotDraw(String label) {
        assertThatThrownBy(() -> new Decoration(label, null)).isInstanceOf(InvalidDecorationException.class);
    }

    @Test
    void description_isSentAsTopLeftTextAndTakesNoCells() {
        var decoration = new Decoration(null, null, "Market price");

        assertThat(decoration.queryString()).isEqualTo("?tl=Market+price");
        assertThat(decoration.freeCells()).isEqualTo(7);
        assertThat(decoration.hasPair()).isFalse();
    }

    @Test
    void description_followsThePair() {
        assertThat(new Decoration("MOCK", "SHR", "MOCK Share Price").queryString())
            .isEqualTo("?pair=MOCK/SHR&tl=MOCK+Share+Price");
    }

    @Test
    void description_encodesCharactersThatWouldChangeTheQuery() {
        assertThat(new Decoration(null, null, "Up 5% & #1? a/b").queryString())
            .isEqualTo("?tl=Up+5%25+%26+%231%3F+a%2Fb");
    }

    @Test
    void description_isTrimmedAndBlankMeansNone() {
        assertThat(new Decoration(null, null, "  MOCK Share Price ").description()).isEqualTo("MOCK Share Price");
        assertThat(new Decoration(null, null, " ")).isEqualTo(Decoration.NONE);
        assertThat(new Decoration("MOCK", "SHR")).isEqualTo(new Decoration("MOCK", "SHR", null));
    }

    @Test
    void description_allowsUpToOneHundredCharacters() {
        assertThat(new Decoration(null, null, "x".repeat(100)).description()).hasSize(100);
        assertThatThrownBy(() -> new Decoration(null, null, "x".repeat(101)))
            .isInstanceOf(InvalidDecorationException.class)
            .hasMessage("Description must be at most 100 characters");
    }

    @ParameterizedTest
    @ValueSource(strings = {"café", "Price €", "line\nbreak", "tab\there"})
    void description_rejectsCharactersTheDeviceCannotDraw(String description) {
        assertThatThrownBy(() -> new Decoration(null, null, description))
            .isInstanceOf(InvalidDecorationException.class)
            .hasMessage("Description can only use plain letters, numbers, spaces and symbols");
    }

    @Test
    void note_isSentAsBottomRightTextAfterTheDescription() {
        assertThat(new Decoration(null, null, null, "Close").queryString()).isEqualTo("?br=Close");
        assertThat(new Decoration("MOCK", "SHR", "MOCK Share Price", "At close").queryString())
            .isEqualTo("?pair=MOCK/SHR&tl=MOCK+Share+Price&br=At+close");
        assertThat(new Decoration(null, null, null, "5% & up").queryString()).isEqualTo("?br=5%25+%26+up");
    }

    @Test
    void note_isTrimmedAndBlankMeansNone() {
        assertThat(new Decoration(null, null, null, " Close ").note()).isEqualTo("Close");
        assertThat(new Decoration(null, null, null, " ")).isEqualTo(Decoration.NONE);
        assertThat(new Decoration("MOCK", "SHR", "MOCK Share Price"))
            .isEqualTo(new Decoration("MOCK", "SHR", "MOCK Share Price", null));
    }

    @Test
    void note_fitsOneCell() {
        assertThat(new Decoration(null, null, null, "x".repeat(16)).note()).hasSize(16);
        assertThatThrownBy(() -> new Decoration(null, null, null, "x".repeat(17)))
            .isInstanceOf(InvalidDecorationException.class)
            .hasMessage("Note must be at most 16 characters");
    }

    @Test
    void note_rejectsCharactersTheDeviceCannotDraw() {
        assertThatThrownBy(() -> new Decoration(null, null, null, "Clôture"))
            .isInstanceOf(InvalidDecorationException.class)
            .hasMessage("Note can only use plain letters, numbers, spaces and symbols");
    }
}
