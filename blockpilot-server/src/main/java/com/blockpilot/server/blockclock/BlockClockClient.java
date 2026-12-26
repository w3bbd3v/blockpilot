package com.blockpilot.server.blockclock;

public interface BlockClockClient {

    void setColor(String rgbHex);

    default void showText(String text) {
        showText(text, Decoration.NONE);
    }

    void showText(String text, Decoration decoration);
}
