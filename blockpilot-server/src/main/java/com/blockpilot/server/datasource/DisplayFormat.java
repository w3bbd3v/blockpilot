package com.blockpilot.server.datasource;

import com.blockpilot.server.blockclock.BlockClockAction;
import com.blockpilot.server.blockclock.Decoration;
import com.blockpilot.server.blockclock.DisplayText;
import com.blockpilot.server.blockclock.ShowText;
import com.blockpilot.server.blockclock.UrlSafeText;

import java.math.BigDecimal;
import java.util.Optional;

/**
 * How a data source's value is shown: the pair label, an optional one-character currency
 * written in front of numbers, and how cents are shown. Values that aren't numbers are shown as text.
 */
public record DisplayFormat(Decoration decoration, String currency, CentsStyle cents) {

    public static final DisplayFormat PLAIN = new DisplayFormat(Decoration.NONE, null, CentsStyle.TRIM);
    /** The currency symbol takes one cell, so it's one character. */
    public static final int CURRENCY_LENGTH = 1;

    public DisplayFormat {
        decoration = decoration == null ? Decoration.NONE : decoration;
        cents = cents == null ? CentsStyle.TRIM : cents;
        currency = currency == null || currency.isBlank() ? null : currency.trim();
        if (currency != null && (currency.length() != CURRENCY_LENGTH || !UrlSafeText.isSafe(currency))) {
            throw new InvalidDataSourceException("Currency must be a single character such as $");
        }
        // Small cents are drawn after the text, over the whole last cell, which wipes the note out.
        if (cents == CentsStyle.SMALL && decoration.note() != null) {
            throw new InvalidDataSourceException("A note can't be shown with small cents: both use the last cell");
        }
    }

    static DisplayFormat of(String topLabel, String bottomLabel, String currency, CentsStyle cents) {
        return new DisplayFormat(Decoration.pair(topLabel, bottomLabel), currency, cents);
    }

    /** What to send to show {@code value}; throws InvalidDisplayTextException when it can't be shown. */
    BlockClockAction render(String value) {
        return parseNumber(value)
            .map(number -> cents.layout().layOut(number, this))
            .orElseGet(() -> new ShowText(new DisplayText(value), decoration));
    }

    /** Cells left for digits once the label and currency are drawn. */
    int digitCells() {
        return currency != null ? decoration.freeCells() - 1 : decoration.freeCells();
    }

    String withCurrency(String number) {
        if (currency == null) {
            return number;
        }
        return number.startsWith("-") ? "-" + currency + number.substring(1) : currency + number;
    }

    private static Optional<BigDecimal> parseNumber(String value) {
        try {
            return Optional.of(new BigDecimal(value.trim()));
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }
}
