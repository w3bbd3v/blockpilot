package com.blockpilot.server.datasource;

import com.blockpilot.server.blockclock.Decoration;
import com.blockpilot.server.blockclock.InvalidDecorationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class DisplaySettingsTest {

    @Test
    void toFormat_buildsTheDisplayFormat() {
        var settings = new DisplaySettings("mock", "shr", " MOCK Share Price ", " Close ", " $ ", CentsStyle.ALWAYS);

        assertThat(settings.toFormat()).isEqualTo(new DisplayFormat(
            Decoration.pair("MOCK", "SHR").withDescription("MOCK Share Price").withNote("Close"), "$", CentsStyle.ALWAYS));
    }

    @Test
    void toFormat_withNothingSet_isPlain() {
        assertThat(new DisplaySettings(null, null, " ", null, "", null).toFormat()).isEqualTo(DisplayFormat.PLAIN);
    }

    @Test
    void from_isTheReverseOfToFormat() {
        var settings = new DisplaySettings("MOCK", "SHR", "MOCK Share Price", null, "$", CentsStyle.SMALL);

        assertThat(DisplaySettings.from(settings.toFormat())).isEqualTo(settings);
    }

    @Test
    void from_aPlainFormat_leavesEveryPartEmpty() {
        assertThat(DisplaySettings.from(DisplayFormat.PLAIN))
            .isEqualTo(new DisplaySettings(null, null, null, null, null, CentsStyle.TRIM));
    }

    static Stream<Arguments> settingsTheClockCannotShow() {
        return Stream.of(
            arguments(new DisplaySettings("STOCK", null, null, null, null, null), "Top label must be 1 to 4 letters or digits"),
            arguments(new DisplaySettings(null, "SHR", null, null, null, null), "A bottom label needs a top label"),
            arguments(new DisplaySettings(null, null, "word ".repeat(30), null, null, null),
                "Description must fit the clock's 7 cells, about 16 characters each: it would be cut off after \"word\""),
            arguments(new DisplaySettings(null, null, null, "x".repeat(17), null, null), "Note must be at most 16 characters"),
            arguments(new DisplaySettings(null, null, null, null, "USD", null), "Currency must be a single character such as $"),
            arguments(new DisplaySettings("MOCK", "SHR", null, "Close", "$", CentsStyle.SMALL),
                "A note can't be shown with small cents: both use the last cell"));
    }

    @ParameterizedTest
    @MethodSource("settingsTheClockCannotShow")
    void toFormat_rejectsWhatTheClockCannotShow_asADataSourceError(DisplaySettings settings, String reason) {
        assertThatThrownBy(settings::toFormat)
            .isInstanceOf(InvalidDataSourceException.class)
            .hasMessage(reason);
    }

    @Test
    void toFormat_keepsTheDecorationErrorAsTheCause() {
        assertThatThrownBy(() -> new DisplaySettings(null, "SHR", null, null, null, null).toFormat())
            .hasCauseInstanceOf(InvalidDecorationException.class);
    }
}
