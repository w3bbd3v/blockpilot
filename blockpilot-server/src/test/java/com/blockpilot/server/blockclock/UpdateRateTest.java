package com.blockpilot.server.blockclock;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class UpdateRateTest {

    @ParameterizedTest
    @ValueSource(ints = {5, 30, 60})
    void acceptsFiveToSixtyMinutes(int minutes) {
        assertThat(new UpdateRate(minutes).minutes()).isEqualTo(minutes);
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0, 4, 61})
    void rejectsRatesTheBlockClockDoesNotSupport(int minutes) {
        assertThatThrownBy(() -> new UpdateRate(minutes))
            .isInstanceOf(InvalidUpdateRateException.class)
            .hasMessage("Update rate must be between 5 and 60 minutes");
    }

    @Test
    void rejectsAMissingRate() {
        assertThatThrownBy(() -> new UpdateRate(null)).isInstanceOf(InvalidUpdateRateException.class);
    }
}
