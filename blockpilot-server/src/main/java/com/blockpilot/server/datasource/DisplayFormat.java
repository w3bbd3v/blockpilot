package com.blockpilot.server.datasource;

import com.blockpilot.server.blockclock.Decoration;
import com.blockpilot.server.blockclock.DisplayText;

/**
 * How a data source's value is shown: the pair label, an optional one-character currency
 * written in front of numbers, and whether to keep cents when they fit.
 */
public record DisplayFormat(Decoration decoration, String currency, boolean showCents) {

    public static final DisplayFormat PLAIN = new DisplayFormat(Decoration.NONE, null, false);

    private static final int CENTS = 2;

    public DisplayFormat {
        decoration = decoration == null ? Decoration.NONE : decoration;
        currency = currency == null || currency.isBlank() ? null : currency.trim();
        if (currency != null && (currency.length() != 1 || !DisplayText.isSupported(currency))) {
            throw new IllegalArgumentException("Currency must be a single character such as $");
        }
    }

    static DisplayFormat of(String topLabel, String bottomLabel, String currency, boolean showCents) {
        return new DisplayFormat(new Decoration(topLabel, bottomLabel), currency, showCents);
    }

    DisplayText render(String value) {
        int digits = currency != null ? decoration.freeCells() - 1 : decoration.freeCells();
        String text = DisplayValueFormatter.fitNumber(value, digits, showCents ? CENTS : 0)
            .map(this::withCurrency)
            .orElse(value);
        return new DisplayText(text).requireFits(decoration);
    }

    private String withCurrency(String number) {
        if (currency == null) {
            return number;
        }
        return number.startsWith("-") ? "-" + currency + number.substring(1) : currency + number;
    }
}
