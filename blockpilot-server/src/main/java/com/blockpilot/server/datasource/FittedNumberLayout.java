package com.blockpilot.server.datasource;

import com.blockpilot.server.blockclock.BlockClockAction;
import com.blockpilot.server.blockclock.DisplayText;
import com.blockpilot.server.blockclock.ShowText;

import java.math.BigDecimal;

/** The number rounded to fit the free cells, keeping {@code minDecimals} when they fit. */
record FittedNumberLayout(int minDecimals) implements NumberLayout {

    @Override
    public BlockClockAction layOut(BigDecimal number, DisplayFormat format) {
        String digits = DisplayValueFormatter.fitNumber(number, format.digitCells(), minDecimals);
        return new ShowText(new DisplayText(format.withCurrency(digits)), format.decoration());
    }
}
