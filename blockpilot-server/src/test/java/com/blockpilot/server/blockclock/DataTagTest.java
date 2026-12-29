package com.blockpilot.server.blockclock;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DataTagTest {

    @ParameterizedTest
    @ValueSource(strings = {"cm.markets.price", "coinbase.ETH-USD.spot", "static.api", "a_b"})
    void acceptsTheClocksTags(String tag) {
        assertThat(new DataTag(tag).value()).isEqualTo(tag);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "a/b", "a b", "a?b", "#x", ".hidden"})
    void rejectsAnythingThatIsNotATag(String tag) {
        assertThatThrownBy(() -> new DataTag(tag))
            .isInstanceOf(InvalidDataTagException.class)
            .hasMessageContaining("letters, digits, dots, dashes and underscores");
    }

    @Test
    void rejectsMissingTag() {
        assertThatThrownBy(() -> new DataTag(null)).isInstanceOf(InvalidDataTagException.class);
    }

    @ParameterizedTest
    @ValueSource(strings = {"next", "redraw"})
    void rejectsTheClocksPickActions(String action) {
        assertThatThrownBy(() -> new DataTag(action))
            .isInstanceOf(InvalidDataTagException.class)
            .hasMessage("\"" + action + "\" is a BlockClock action, not a data tag");
    }
}
