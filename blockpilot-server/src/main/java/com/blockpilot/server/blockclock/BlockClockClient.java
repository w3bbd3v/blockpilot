package com.blockpilot.server.blockclock;

public interface BlockClockClient {

    void setColor(String rgbHex);

    FlashResult flashLights();

    default void showText(DisplayText text) {
        showText(text, Decoration.NONE);
    }

    void showText(DisplayText text, Decoration decoration);

    void showImage(ImagePlacement placement);

    void showOverUnder(OverUnderText text);

    void reboot();

    /** There is no power-up API: the BlockClock must then be switched on by hand. */
    void powerDown();

    void pauseUpdates();

    void resumeUpdates();

    void setUpdateRate(UpdateRate rate);
}
