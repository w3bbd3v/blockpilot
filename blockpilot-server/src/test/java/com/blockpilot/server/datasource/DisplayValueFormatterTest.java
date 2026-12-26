package com.blockpilot.server.datasource;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

class DisplayValueFormatterTest {

    @ParameterizedTest
    @CsvSource({
        "45000, 7, 45000",
        "142.57, 7, 142.57",
        "97123.456789, 7, 97123.46",
        "0.000123456, 7, 0.000123",
        "1234567.89, 7, 1234568",
        "-12.3456789, 7, -12.3457",
        "45000.00000000, 7, 45000",
        "1E+3, 7, 1000",
        "248.8, 5, 248.8",
        "248.8765, 5, 248.88",
        "97123.456789, 5, 97123",
        "1570.95, 6, 1570.95",
    })
    void fitNumber_roundsToTheFreePositions(String raw, int positions, String expected) {
        assertThat(DisplayValueFormatter.fitNumber(raw, positions, 0)).contains(expected);
    }

    @ParameterizedTest
    @CsvSource({
        "248.80, 5, 248.80",
        "250, 5, 250.00",
        "0.5, 5, 0.50",
        "248.8765, 5, 248.88",
        "1234.56, 5, 1234.6",
        "1234, 5, 1234",
        "97123.46, 5, 97123",
        "0.000123456, 7, 0.000123",
        "248.8765, 7, 248.8765",
        "-3.1, 5, -3.10",
    })
    void fitNumber_keepsMinimumDecimalsWhenThereIsRoom(String raw, int positions, String expected) {
        assertThat(DisplayValueFormatter.fitNumber(raw, positions, 2)).contains(expected);
    }

    @Test
    void fitNumber_isEmptyForText() {
        assertThat(DisplayValueFormatter.fitNumber("HODL", 7, 0)).isEmpty();
    }
}
