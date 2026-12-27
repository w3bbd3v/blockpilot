package com.blockpilot.server.datasource;

import com.blockpilot.server.blockclock.Decoration;
import com.blockpilot.server.blockclock.DisplayText;
import com.blockpilot.server.blockclock.InvalidDisplayTextException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DisplayFormatTest {

    private static final DisplayFormat LABELLED = DisplayFormat.of("MOCK", "USD", null, false);
    private static final DisplayFormat PRICE = DisplayFormat.of("MOCK", "USD", "$", true);

    @Test
    void plain_usesAllSevenCells() {
        assertThat(DisplayFormat.PLAIN.render("45000")).isEqualTo(new DisplayText("45000"));
        assertThat(DisplayFormat.PLAIN.render("97123.456789")).isEqualTo(new DisplayText("97123.46"));
    }

    @Test
    void labels_leaveSixCells() {
        assertThat(LABELLED.render("97123.456789")).isEqualTo(new DisplayText("97123.5"));
    }

    @Test
    void withoutCents_dropsTrailingZeros() {
        assertThat(LABELLED.render("157.10")).isEqualTo(new DisplayText("157.1"));
    }

    @Test
    void withCents_keepsTwoDecimals() {
        assertThat(DisplayFormat.of("MOCK", "USD", null, true).render("157.1")).isEqualTo(new DisplayText("157.10"));
    }

    @Test
    void currency_isWrittenBeforeThePrice() {
        assertThat(PRICE.render("157.05")).isEqualTo(new DisplayText("$157.05"));
    }

    @Test
    void currency_leavesOneFewerCellForDigits() {
        assertThat(PRICE.render("97123.456789")).isEqualTo(new DisplayText("$97123"));
    }

    @Test
    void currency_putsTheSignFirst() {
        assertThat(DisplayFormat.of("MOCK", "CHG", "$", true).render("-3.1")).isEqualTo(new DisplayText("-$3.10"));
    }

    @Test
    void textValues_arePassedThrough() {
        assertThat(DisplayFormat.PLAIN.render("A pear")).isEqualTo(new DisplayText("A pear"));
    }

    @Test
    void textTheClockCannotShow_isRejected() {
        assertThatThrownBy(() -> DisplayFormat.PLAIN.render("2026/12/25")).isInstanceOf(InvalidDisplayTextException.class);
    }

    @Test
    void of_normalizesLabelsAndCurrency() {
        var format = DisplayFormat.of("mock", "usd", " $ ", true);

        assertThat(format.decoration()).isEqualTo(new Decoration("MOCK", "USD"));
        assertThat(format.currency()).isEqualTo("$");
        assertThat(format.showCents()).isTrue();
    }

    @Test
    void of_treatsBlankCurrencyAsNone() {
        assertThat(DisplayFormat.of(null, null, " ", false)).isEqualTo(DisplayFormat.PLAIN);
    }

    @ParameterizedTest
    @ValueSource(strings = {"USD", "/", "$$"})
    void rejectsCurrencyThatIsNotOneSafeCharacter(String currency) {
        assertThatThrownBy(() -> DisplayFormat.of(null, null, currency, false)).isInstanceOf(IllegalArgumentException.class);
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
}
