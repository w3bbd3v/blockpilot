package com.blockpilot.server.datasource;

import com.blockpilot.server.blockclock.CellPosition;
import com.blockpilot.server.blockclock.CommandSequence;
import com.blockpilot.server.blockclock.Decoration;
import com.blockpilot.server.blockclock.DisplayText;
import com.blockpilot.server.blockclock.OverUnderText;
import com.blockpilot.server.blockclock.ShowOverUnder;
import com.blockpilot.server.blockclock.ShowText;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class RenderedValueTest {

    private static final Decoration LABEL = new Decoration("MOCK", "USD");

    @Test
    void withoutSmallCents_isJustTheText() {
        assertThat(RenderedValue.of(new DisplayText("$157.05")).toAction(LABEL))
            .isEqualTo(new ShowText(new DisplayText("$157.05"), LABEL));
    }

    @Test
    void withSmallCents_showsTheTextThenTheCents() {
        assertThat(new RenderedValue(new DisplayText("$1557"), ".90").toAction(LABEL)).isEqualTo(CommandSequence.of(
            new ShowText(new DisplayText("$1557"), LABEL),
            new ShowOverUnder(new OverUnderText(CellPosition.LAST, ".90", ""))));
    }
}
