package com.blockpilot.server.blockclock;

public interface BlockClockClient {

    void setColor(String rgbHex);

    default void showText(DisplayText text) {
        showText(text, Decoration.NONE);
    }

    void showText(DisplayText text, Decoration decoration);

    void reboot();

    void pauseUpdates();

    void resumeUpdates();

    void setUpdateRate(UpdateRate rate);
}
