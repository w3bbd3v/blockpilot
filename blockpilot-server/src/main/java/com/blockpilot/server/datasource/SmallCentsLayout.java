package com.blockpilot.server.datasource;

import com.blockpilot.server.blockclock.BlockClockAction;
import com.blockpilot.server.blockclock.CellPosition;
import com.blockpilot.server.blockclock.CommandSequence;
import com.blockpilot.server.blockclock.Decoration;
import com.blockpilot.server.blockclock.DisplayText;
import com.blockpilot.server.blockclock.InvalidDisplayTextException;
import com.blockpilot.server.blockclock.OverUnderText;
import com.blockpilot.server.blockclock.ShowOverUnder;
import com.blockpilot.server.blockclock.ShowText;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * The whole part right-aligned in the big cells, then the cents (".90") small at the top of the
 * last cell. The text goes first: showing text redraws every cell, the last one included.
 */
final class SmallCentsLayout implements NumberLayout {

    private static final int CENTS = 2;

    @Override
    public BlockClockAction layOut(BigDecimal number, DisplayFormat format) {
        BigDecimal rounded = number.setScale(CENTS, RoundingMode.HALF_UP);
        String digits = rounded.abs().toPlainString();
        int point = digits.indexOf('.');
        String whole = format.withCurrency((rounded.signum() < 0 ? "-" : "") + digits.substring(0, point));

        Decoration decoration = format.decoration();
        int cells = decoration.freeCells() - 1;
        if (whole.length() > cells) {
            String beside = decoration.freeCells() < DisplayText.CELLS ? "the label and cents" : "the cents";
            throw new InvalidDisplayTextException("Text must fit the " + cells + " cells left beside " + beside);
        }
        String rightAligned = " ".repeat(cells - whole.length()) + whole;

        return CommandSequence.of(
            new ShowText(new DisplayText(rightAligned), decoration),
            new ShowOverUnder(new OverUnderText(CellPosition.LAST, digits.substring(point), "")));
    }
}
