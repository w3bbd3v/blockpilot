package com.blockpilot.server.datasource;

import com.blockpilot.server.blockclock.CellPosition;
import com.blockpilot.server.blockclock.CommandSequence;
import com.blockpilot.server.blockclock.Decoration;
import com.blockpilot.server.blockclock.DisplayText;
import com.blockpilot.server.blockclock.InvalidDisplayTextException;
import com.blockpilot.server.blockclock.OverUnderText;
import com.blockpilot.server.blockclock.ShowOverUnder;
import com.blockpilot.server.blockclock.ShowText;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DisplayFormatTest {

    private static final Decoration MOCK_USD = Decoration.pair("MOCK", "USD");
    private static final DisplayFormat LABELLED = DisplayFormat.of("MOCK", "USD", null, CentsStyle.TRIM);
    private static final DisplayFormat PRICE = DisplayFormat.of("MOCK", "USD", "$", CentsStyle.ALWAYS);
    private static final DisplayFormat SMALL_CENTS_PRICE = DisplayFormat.of("MOCK", "USD", "$", CentsStyle.SMALL);

    private static ShowText text(String text, Decoration decoration) {
        return new ShowText(new DisplayText(text), decoration);
    }

    private static CommandSequence textThenCents(String text, Decoration decoration, String cents) {
        return CommandSequence.of(text(text, decoration), new ShowOverUnder(new OverUnderText(CellPosition.LAST, cents, "")));
    }

    @Test
    void plain_usesAllSevenCells() {
        assertThat(DisplayFormat.PLAIN.render("45000")).isEqualTo(text("45000", Decoration.NONE));
        assertThat(DisplayFormat.PLAIN.render("97123.456789")).isEqualTo(text("97123.46", Decoration.NONE));
    }

    @Test
    void labels_leaveSixCells() {
        assertThat(LABELLED.render("97123.456789")).isEqualTo(text("97123.5", MOCK_USD));
    }

    @Test
    void trim_dropsTrailingZeros() {
        assertThat(LABELLED.render("157.10")).isEqualTo(text("157.1", MOCK_USD));
    }

    @Test
    void always_keepsTwoDecimals() {
        assertThat(DisplayFormat.of("MOCK", "USD", null, CentsStyle.ALWAYS).render("157.1")).isEqualTo(text("157.10", MOCK_USD));
    }

    @Test
    void currency_isWrittenBeforeThePrice() {
        assertThat(PRICE.render("157.05")).isEqualTo(text("$157.05", MOCK_USD));
    }

    @Test
    void currency_leavesOneFewerCellForDigits() {
        assertThat(PRICE.render("97123.456789")).isEqualTo(text("$97123", MOCK_USD));
    }

    @Test
    void currency_putsTheSignFirst() {
        var change = Decoration.pair("MOCK", "CHG");
        assertThat(DisplayFormat.of("MOCK", "CHG", "$", CentsStyle.ALWAYS).render("-3.1")).isEqualTo(text("-$3.10", change));
    }

    @Test
    void textValues_arePassedThrough() {
        assertThat(DisplayFormat.PLAIN.render("A pear")).isEqualTo(text("A pear", Decoration.NONE));
    }

    @Test
    void textTheClockCannotShow_isRejected() {
        assertThatThrownBy(() -> DisplayFormat.PLAIN.render("2026/12/25")).isInstanceOf(InvalidDisplayTextException.class);
    }

    @Test
    void textLongerThanTheDisplay_isRejected() {
        assertThatThrownBy(() -> DisplayFormat.PLAIN.render("A long label")).isInstanceOf(InvalidDisplayTextException.class);
    }

    @Test
    void textMustFitBesideTheLabel() {
        assertThatThrownBy(() -> LABELLED.render("Bitcoin")).isInstanceOf(InvalidDisplayTextException.class);
    }

    @Test
    void numberTooBigToFit_isRejected() {
        assertThatThrownBy(() -> PRICE.render("1234567")).isInstanceOf(InvalidDisplayTextException.class);
    }

    @Test
    void of_normalizesLabelsAndCurrency() {
        var format = DisplayFormat.of("mock", "usd", " $ ", CentsStyle.ALWAYS);

        assertThat(format.decoration()).isEqualTo(MOCK_USD);
        assertThat(format.currency()).isEqualTo("$");
        assertThat(format.cents()).isEqualTo(CentsStyle.ALWAYS);
    }

    @Test
    void of_treatsBlankCurrencyAndMissingCentsAsPlain() {
        assertThat(DisplayFormat.of(null, null, " ", null)).isEqualTo(DisplayFormat.PLAIN);
    }

    @ParameterizedTest
    @ValueSource(strings = {"USD", "/", "$$"})
    void rejectsCurrencyThatIsNotOneSafeCharacter(String currency) {
        assertThatThrownBy(() -> DisplayFormat.of(null, null, currency, CentsStyle.TRIM))
            .isInstanceOf(InvalidDataSourceException.class)
            .hasMessage("Currency must be a single character such as $");
    }

    @Test
    void small_showsTheWholePartThenTheCentsInTheLastCell() {
        assertThat(SMALL_CENTS_PRICE.render("1557.9")).isEqualTo(textThenCents("$1557", MOCK_USD, ".90"));
    }

    @Test
    void small_rightAlignsTheWholePartAgainstTheCents() {
        assertThat(SMALL_CENTS_PRICE.render("157.05")).isEqualTo(textThenCents(" $157", MOCK_USD, ".05"));
        assertThat(DisplayFormat.of(null, null, null, CentsStyle.SMALL).render("157.05"))
            .isEqualTo(textThenCents("   157", Decoration.NONE, ".05"));
    }

    @Test
    void small_roundsToTheNearestCent() {
        assertThat(SMALL_CENTS_PRICE.render("1557.899")).isEqualTo(textThenCents("$1557", MOCK_USD, ".90"));
        assertThat(SMALL_CENTS_PRICE.render("1557.996")).isEqualTo(textThenCents("$1558", MOCK_USD, ".00"));
    }

    @Test
    void small_putsTheSignFirst() {
        assertThat(SMALL_CENTS_PRICE.render("-3.1")).isEqualTo(textThenCents("  -$3", MOCK_USD, ".10"));
    }

    @Test
    void small_rejectsAWholePartTooBigToFit() {
        assertThatThrownBy(() -> SMALL_CENTS_PRICE.render("12345.67"))
            .isInstanceOf(InvalidDisplayTextException.class)
            .hasMessage("Text must fit the 5 cells left beside the label and cents");
    }

    @Test
    void small_showsTextValuesAsIs() {
        assertThat(DisplayFormat.of(null, null, null, CentsStyle.SMALL).render("A pear")).isEqualTo(text("A pear", Decoration.NONE));
    }

    @Test
    void small_refusesANoteBecauseTheCentsWipeItOut() {
        var withNote = Decoration.pair("MOCK", "SHR").withNote("Close");

        assertThatThrownBy(() -> new DisplayFormat(withNote, "$", CentsStyle.SMALL))
            .isInstanceOf(InvalidDataSourceException.class)
            .hasMessage("A note can't be shown with small cents: both use the last cell");
        assertThat(new DisplayFormat(withNote, "$", CentsStyle.ALWAYS).decoration().note()).isEqualTo("Close");
    }
}
