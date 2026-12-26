package com.blockpilot.server.datasource;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;

/**
 * The BlockClock cannot fit more digits than it has free positions, so numbers are rounded
 * to fit. Dots combine with the preceding digit and take no position. Trailing zeros are
 * dropped, except that {@code minDecimals} are kept when all of them fit (e.g. cents in a price).
 */
final class DisplayValueFormatter {

    private DisplayValueFormatter() {
    }

    static Optional<String> fitNumber(String raw, int positions, int minDecimals) {
        try {
            return Optional.of(fitToDisplay(new BigDecimal(raw.trim()), positions, minDecimals));
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }

    private static String fitToDisplay(BigDecimal value, int positions, int minDecimals) {
        int signPositions = value.signum() < 0 ? 1 : 0;
        int integerDigits = value.abs().setScale(0, RoundingMode.DOWN).toPlainString().length();
        int decimals = Math.max(0, positions - signPositions - integerDigits);

        BigDecimal rounded = value.setScale(decimals, RoundingMode.HALF_UP).stripTrailingZeros();
        int scale = Math.max(0, decimals >= minDecimals ? Math.max(rounded.scale(), minDecimals) : rounded.scale());
        return rounded.setScale(scale).toPlainString();
    }
}
