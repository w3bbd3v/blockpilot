package com.blockpilot.server.blockclock;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ImagePlacementTest {

    @ParameterizedTest
    @ValueSource(ints = {0, 3, 6})
    void acceptsEveryCell(int position) {
        assertThat(new ImagePlacement(position, BlockClockImage.HONEY).position()).isEqualTo(position);
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 7})
    void rejectsPositionsOffTheDisplay(int position) {
        assertThatThrownBy(() -> new ImagePlacement(position, BlockClockImage.HONEY))
            .isInstanceOf(InvalidImageException.class)
            .hasMessage("Position must be between 0 and 6");
    }

    @Test
    void rejectsMissingValues() {
        assertThatThrownBy(() -> new ImagePlacement(null, BlockClockImage.HONEY)).isInstanceOf(InvalidImageException.class);
        assertThatThrownBy(() -> new ImagePlacement(0, null)).isInstanceOf(InvalidImageException.class);
    }

    @ParameterizedTest
    @EnumSource(BlockClockImage.class)
    void everyImageRoundTripsThroughItsApiName(BlockClockImage image) {
        assertThat(BlockClockImage.fromApiName(image.apiName())).isEqualTo(image);
    }

    @Test
    void unknownImageNamesListTheBuiltInOnes() {
        assertThatThrownBy(() -> BlockClockImage.fromApiName("Bitcoin"))
            .isInstanceOf(InvalidImageException.class)
            .hasMessage("Image must be one of bitcoin, litecoin, bar, od_wordmark, register, honey, yellow_stars, yellow_1, comma, dot");
    }
}
