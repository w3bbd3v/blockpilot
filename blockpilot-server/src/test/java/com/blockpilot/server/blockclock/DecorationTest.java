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
        var decoration = Decoration.pair("MOCK", "SHR");

        assertThat(decoration.freeCells()).isEqualTo(6);
        assertThat(decoration.queryString()).isEqualTo("?pair=MOCK/SHR");
        assertThat(decoration.hasPair()).isTrue();
    }

    @Test
    void topLabelAlone_showsASingleCode() {
        assertThat(Decoration.pair("MOCK", null).queryString()).isEqualTo("?pair=MOCK");
    }

    @Test
    void labelsAreTrimmedAndUpperCasedAndBlanksIgnored() {
        assertThat(Decoration.pair(" mock ", "shr")).isEqualTo(Decoration.pair("MOCK", "SHR"));
        assertThat(Decoration.pair(" ", "")).isEqualTo(Decoration.NONE);
    }

    @Test
    void rejectsBottomLabelWithoutTopLabel() {
        assertThatThrownBy(() -> Decoration.pair(null, "SHR"))
            .isInstanceOf(InvalidDecorationException.class)
            .hasMessageContaining("top label");
    }

    @ParameterizedTest
    @ValueSource(strings = {"STOCK", "A/B", "A B", "€"})
    void rejectsLabelsTheDeviceCannotDraw(String label) {
        assertThatThrownBy(() -> Decoration.pair(label, null)).isInstanceOf(InvalidDecorationException.class);
    }

    @Test
    void description_isSentAsTopLeftTextAndTakesNoCells() {
        var decoration = Decoration.NONE.withDescription("Market price");

        assertThat(decoration.queryString()).isEqualTo("?tl=Market+price");
        assertThat(decoration.freeCells()).isEqualTo(7);
        assertThat(decoration.hasPair()).isFalse();
    }

    @Test
    void description_followsThePair() {
        assertThat(Decoration.pair("MOCK", "SHR").withDescription("MOCK Share Price").queryString())
            .isEqualTo("?pair=MOCK/SHR&tl=MOCK+Share+Price");
    }

    @Test
    void description_encodesCharactersThatWouldChangeTheQuery() {
        assertThat(Decoration.NONE.withDescription("Up 5% & #1? a/b").queryString())
            .isEqualTo("?tl=Up+5%25+%26+%231%3F+a%2Fb");
    }

    @Test
    void description_isTrimmedAndBlankMeansNone() {
        assertThat(Decoration.NONE.withDescription("  MOCK Share Price ").description()).isEqualTo("MOCK Share Price");
        assertThat(Decoration.NONE.withDescription(" ")).isEqualTo(Decoration.NONE);
    }

    /** Eight lines on the clock, one more than it has cells: the rhyme's last word would be lost. */
    private static final String TOO_LONG =
        "Babbage dreamed and Ada wrote, Turing cracked the code, ENIAC hummed, the chip was born, and Unix paved the road";

    @Test
    void descriptionLines_wrapBetweenWordsSixteenCharactersACell_asTheClockDraws() {
        assertThat(Decoration.descriptionLines("Coinbase ETH-USD Spot")).containsExactly("Coinbase ETH-USD", "Spot");
        assertThat(Decoration.descriptionLines(TOO_LONG)).containsExactly(
            "Babbage dreamed", "and Ada wrote,", "Turing cracked", "the code, ENIAC", "hummed, the chip",
            "was born, and", "Unix paved the", "road");
    }

    @Test
    void descriptionLines_cutAWordTooLongForOneCell() {
        assertThat(Decoration.descriptionLines("Supercalifragilisticexpialidocious"))
            .containsExactly("Supercalifragili", "sticexpialidocio", "us");
    }

    @Test
    void description_mustFitTheSevenCells_andSaysWhereTheClockWouldStop() {
        assertThatThrownBy(() -> Decoration.NONE.withDescription(TOO_LONG))
            .isInstanceOf(InvalidDecorationException.class)
            .hasMessage("Description must fit the clock's 7 cells, about 16 characters each: it would be cut off after \"the\"");
    }

    @Test
    void description_thatFillsExactlySevenCells_isAllowed() {
        var fits = "Babbage dreamed and Ada wrote, Turing cracked the code, ENIAC hummed, then Unix paved the road";

        assertThat(Decoration.NONE.withDescription(fits).description()).isEqualTo(fits);
        assertThat(Decoration.NONE.withDescription("x".repeat(112)).description()).hasSize(112);
        assertThatThrownBy(() -> Decoration.NONE.withDescription("x".repeat(113))).isInstanceOf(InvalidDecorationException.class);
    }

    @ParameterizedTest
    @ValueSource(strings = {"café", "Price €", "line\nbreak", "tab\there"})
    void description_rejectsCharactersTheDeviceCannotDraw(String description) {
        assertThatThrownBy(() -> Decoration.NONE.withDescription(description))
            .isInstanceOf(InvalidDecorationException.class)
            .hasMessage("Description can only use plain letters, numbers, spaces and symbols");
    }

    @Test
    void note_isSentAsBottomRightTextAfterTheDescription() {
        assertThat(Decoration.NONE.withNote("Close").queryString()).isEqualTo("?br=Close");
        assertThat(Decoration.pair("MOCK", "SHR").withDescription("MOCK Share Price").withNote("At close").queryString())
            .isEqualTo("?pair=MOCK/SHR&tl=MOCK+Share+Price&br=At+close");
        assertThat(Decoration.NONE.withNote("5% & up").queryString()).isEqualTo("?br=5%25+%26+up");
    }

    @Test
    void note_isTrimmedAndBlankMeansNone() {
        assertThat(Decoration.NONE.withNote(" Close ").note()).isEqualTo("Close");
        assertThat(Decoration.NONE.withNote(" ")).isEqualTo(Decoration.NONE);
    }

    @Test
    void withMethods_returnACopyWithOnePartChanged() {
        var price = Decoration.pair("MOCK", "SHR").withDescription("MOCK Share Price");

        assertThat(price.withNote("Close")).isEqualTo(new Decoration("MOCK", "SHR", "MOCK Share Price", "Close"));
        assertThat(price.withDescription("MOCK at close")).isEqualTo(new Decoration("MOCK", "SHR", "MOCK at close", null));
        assertThat(price.withDescription(null)).isEqualTo(Decoration.pair("MOCK", "SHR"));
        assertThat(price).isEqualTo(new Decoration("MOCK", "SHR", "MOCK Share Price", null));
    }

    @Test
    void withMethods_validateLikeTheConstructor() {
        var price = Decoration.pair("MOCK", "SHR");

        assertThatThrownBy(() -> price.withNote("x".repeat(17))).isInstanceOf(InvalidDecorationException.class);
        assertThatThrownBy(() -> price.withDescription("Café")).isInstanceOf(InvalidDecorationException.class);
    }

    @Test
    void note_fitsOneCell() {
        assertThat(Decoration.NONE.withNote("x".repeat(16)).note()).hasSize(16);
        assertThatThrownBy(() -> Decoration.NONE.withNote("x".repeat(17)))
            .isInstanceOf(InvalidDecorationException.class)
            .hasMessage("Note must be at most 16 characters");
    }

    @Test
    void note_rejectsCharactersTheDeviceCannotDraw() {
        assertThatThrownBy(() -> Decoration.NONE.withNote("Clôture"))
            .isInstanceOf(InvalidDecorationException.class)
            .hasMessage("Note can only use plain letters, numbers, spaces and symbols");
    }
}
