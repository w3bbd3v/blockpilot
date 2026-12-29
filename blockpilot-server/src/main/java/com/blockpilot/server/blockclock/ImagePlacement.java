package com.blockpilot.server.blockclock;

/** A built-in image in one of the display's cells. */
public record ImagePlacement(CellPosition position, BlockClockImage image) {

    public ImagePlacement {
        CellPosition.required(position);
        if (image == null) {
            throw new InvalidImageException("Image must not be missing");
        }
    }
}
