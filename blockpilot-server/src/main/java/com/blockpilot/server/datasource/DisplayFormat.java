package com.blockpilot.server.datasource;

import com.blockpilot.server.blockclock.Decoration;
import com.blockpilot.server.blockclock.DisplayText;
import com.blockpilot.server.blockclock.InvalidDisplayTextException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;

/**
 * How a data source's value is shown: the pair label, an optional one-character currency
 * written in front of numbers, and how cents are shown. With {@code smallCents}, numbers are
 * drawn like the BlockClock's own prices: the whole part right-aligned in the big cells and
 * the cents (".90") small at the top of the last cell.
 */
public record DisplayFormat(Decoration decoration, String currency, boolean showCents, boolean smallCents) {

    public static final DisplayFormat PLAIN = new DisplayFormat(Decoration.NONE, null, false, false);

    private static final int CENTS = 2;

    public DisplayFormat {
        decoration = decoration == null ? Decoration.NONE : decoration;
        currency = currency == null || currency.isBlank() ? null : currency.trim();
        if (currency != null && (currency.length() != 1 || !DisplayText.isSupported(currency))) {
            throw new IllegalArgumentException("Currency must be a single character such as $");
        }
    }

    static DisplayFormat of(String topLabel, String bottomLabel, String currency, boolean showCents, boolean smallCents) {
        return new DisplayFormat(new Decoration(topLabel, bottomLabel), currency, showCents, smallCents);
    }

    RenderedValue render(String value) {
        if (smallCents) {
            Optional<BigDecimal> number = parseNumber(value);
            if (number.isPresent()) {
                return withSmallCents(number.get());
            }
        }
        int digits = currency != null ? decoration.freeCells() - 1 : decoration.freeCells();
        String text = DisplayValueFormatter.fitNumber(value, digits, showCents ? CENTS : 0)
            .map(this::withCurrency)
            .orElse(value);
        return RenderedValue.of(new DisplayText(text).requireFits(decoration));
    }

    private RenderedValue withSmallCents(BigDecimal number) {
        BigDecimal rounded = number.setScale(CENTS, RoundingMode.HALF_UP);
        String digits = rounded.abs().toPlainString();
        int point = digits.indexOf('.');
        String whole = withCurrency((rounded.signum() < 0 ? "-" : "") + digits.substring(0, point));

        int cells = decoration.freeCells() - 1;
        if (whole.length() > cells) {
            String beside = decoration.freeCells() < DisplayText.CELLS ? "the label and cents" : "the cents";
            throw new InvalidDisplayTextException("Text must fit the " + cells + " cells left beside " + beside);
        }
        String rightAligned = " ".repeat(cells - whole.length()) + whole;
        return new RenderedValue(new DisplayText(rightAligned), digits.substring(point));
    }

    private static Optional<BigDecimal> parseNumber(String value) {
        try {
            return Optional.of(new BigDecimal(value.trim()));
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }

    private String withCurrency(String number) {
        if (currency == null) {
            return number;
        }
        return number.startsWith("-") ? "-" + currency + number.substring(1) : currency + number;
    }
}
