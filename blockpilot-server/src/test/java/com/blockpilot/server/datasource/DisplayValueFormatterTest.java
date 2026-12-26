package com.blockpilot.server.datasource;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

class DisplayValueFormatterTest {

    @ParameterizedTest
    @CsvSource({
        "45000, 45000",
        "142.57, 142.57",
        "97123.456789, 97123.46",
        "0.000123456, 0.000123",
        "1234567.89, 1234568",
        "-12.3456789, -12.3457",
        "45000.00000000, 45000",
        "1E+3, 1000",
        "HODL, HODL",
    })
    void format_fitsNumbersIntoSevenDigitPositions(String raw, String expected) {
        assertThat(DisplayValueFormatter.format(raw)).isEqualTo(expected);
    }
}
