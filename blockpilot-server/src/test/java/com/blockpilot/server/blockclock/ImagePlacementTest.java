package com.blockpilot.server.blockclock;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ImagePlacementTest {

    @Test
    void placesAnImageInACell() {
        var placement = new ImagePlacement(new CellPosition(3), BlockClockImage.HONEY);

        assertThat(placement.position().index()).isEqualTo(3);
        assertThat(placement.image()).isEqualTo(BlockClockImage.HONEY);
    }

    @Test
    void rejectsMissingValues() {
        assertThatThrownBy(() -> new ImagePlacement(null, BlockClockImage.HONEY))
            .isInstanceOf(InvalidCellPositionException.class);
        assertThatThrownBy(() -> new ImagePlacement(CellPosition.LAST, null))
            .isInstanceOf(InvalidImageException.class)
            .hasMessage("Image must not be missing");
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
