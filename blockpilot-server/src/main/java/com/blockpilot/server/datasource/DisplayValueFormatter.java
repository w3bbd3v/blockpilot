package com.blockpilot.server.datasource;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * The BlockClock trims text that exceeds its seven digit positions from the left,
 * so numbers are rounded to fit. Dots combine with the preceding digit and take no position.
 */
final class DisplayValueFormatter {

    private static final int DIGIT_POSITIONS = 7;

    private DisplayValueFormatter() {
    }

    static String format(String raw) {
        try {
            return fitToDisplay(new BigDecimal(raw.trim()));
        } catch (NumberFormatException e) {
            return raw;
        }
    }

    private static String fitToDisplay(BigDecimal value) {
        int signPositions = value.signum() < 0 ? 1 : 0;
        int integerDigits = value.abs().setScale(0, RoundingMode.DOWN).toPlainString().length();
        int decimals = Math.max(0, DIGIT_POSITIONS - signPositions - integerDigits);

        BigDecimal rounded = value.setScale(decimals, RoundingMode.HALF_UP).stripTrailingZeros();
        return rounded.scale() < 0 ? rounded.setScale(0).toPlainString() : rounded.toPlainString();
    }
}
