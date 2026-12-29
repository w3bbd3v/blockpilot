package com.blockpilot.server.blockclock;

import java.util.regex.Pattern;

/**
 * One of the BlockClock's own data feeds, such as "cm.markets.price" or "coinbase.ETH-USD.spot".
 * "next" and "redraw" aren't tags: the device reads them as {@link PickNext} and {@link Redraw}.
 */
public record DataTag(String value) {

    private static final Pattern TAG = Pattern.compile("[A-Za-z0-9][A-Za-z0-9._-]*");

    public DataTag {
        if (value == null || !TAG.matcher(value).matches()) {
            throw new InvalidDataTagException(
                "A data tag is letters, digits, dots, dashes and underscores, such as cm.markets.price");
        }
        if (value.equals("next") || value.equals("redraw")) {
            throw new InvalidDataTagException("\"" + value + "\" is a BlockClock action, not a data tag");
        }
    }

    @Override
    public String toString() {
        return value;
    }
}
