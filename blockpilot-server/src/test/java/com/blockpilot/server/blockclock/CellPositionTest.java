package com.blockpilot.server.blockclock;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CellPositionTest {

    @ParameterizedTest
    @ValueSource(ints = {0, 3, 6})
    void acceptsEveryCell(int index) {
        assertThat(new CellPosition(index).index()).isEqualTo(index);
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 7})
    void rejectsPositionsOffTheDisplay(int index) {
        assertThatThrownBy(() -> new CellPosition(index))
            .isInstanceOf(InvalidCellPositionException.class)
            .hasMessage("Position must be between 0 and 6");
    }

    @Test
    void of_rejectsAMissingPosition() {
        assertThatThrownBy(() -> CellPosition.of(null))
            .isInstanceOf(InvalidCellPositionException.class)
            .hasMessage("Position must be between 0 and 6");
        assertThat(CellPosition.of(2)).isEqualTo(new CellPosition(2));
    }

    @Test
    void lastIsTheRightmostCell() {
        assertThat(CellPosition.LAST.index()).isEqualTo(6);
    }

    @Test
    void isAnInvalidBlockClockRequest() {
        assertThatThrownBy(() -> new CellPosition(7)).isInstanceOf(InvalidBlockClockRequestException.class);
    }
}
