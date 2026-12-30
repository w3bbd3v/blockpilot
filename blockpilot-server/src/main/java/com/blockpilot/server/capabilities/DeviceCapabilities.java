package com.blockpilot.server.capabilities;

import com.blockpilot.server.blockclock.BlockClockImage;
import com.blockpilot.server.blockclock.Decoration;
import com.blockpilot.server.blockclock.DisplayText;
import com.blockpilot.server.blockclock.UpdateRate;
import com.blockpilot.server.datasource.DisplayFormat;

import java.util.Arrays;
import java.util.List;

/**
 * What the BlockClock can show and accept, served to the client so the limits live in one place:
 * the server's own rules, read from the classes that enforce them.
 *
 * @param cells                   cells across the display
 * @param updateRate              how often the clock may refresh its own data
 * @param images                  the built-in images, in the order to offer them
 * @param pairLabelMaxLength      longest top or bottom label of a pair
 * @param currencyLength          length of a currency symbol
 * @param descriptionCharsPerCell how much of the description the clock fits over each cell
 * @param noteMaxLength           longest note
 */
public record DeviceCapabilities(int cells, UpdateRateRange updateRate, List<Image> images, int pairLabelMaxLength,
                                 int currencyLength, int descriptionCharsPerCell, int noteMaxLength) {

    public record UpdateRateRange(int minMinutes, int maxMinutes) {}

    public record Image(String name, String label) {}

    public DeviceCapabilities {
        images = List.copyOf(images);
    }

    static DeviceCapabilities current() {
        return new DeviceCapabilities(
            DisplayText.CELLS,
            new UpdateRateRange(UpdateRate.MIN_MINUTES, UpdateRate.MAX_MINUTES),
            Arrays.stream(BlockClockImage.values()).map(image -> new Image(image.apiName(), image.label())).toList(),
            Decoration.MAX_PAIR_LABEL,
            DisplayFormat.CURRENCY_LENGTH,
            Decoration.DESCRIPTION_CHARS_PER_CELL,
            Decoration.MAX_NOTE);
    }
}
