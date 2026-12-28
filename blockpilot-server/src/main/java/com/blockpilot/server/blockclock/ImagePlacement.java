package com.blockpilot.server.blockclock;

/** A built-in image in one of the display's cells, numbered 0 (far left) to 6 (far right). */
public record ImagePlacement(Integer position, BlockClockImage image) {

    private static final int LAST_POSITION = DisplayText.CELLS - 1;

    public ImagePlacement {
        if (position == null || position < 0 || position > LAST_POSITION) {
            throw new InvalidImageException("Position must be between 0 and " + LAST_POSITION);
        }
        if (image == null) {
            throw new InvalidImageException("Image must not be missing");
        }
    }
}
