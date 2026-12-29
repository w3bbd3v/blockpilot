package com.blockpilot.server.blockclock;

public record SetColor(String rgbHex) implements BlockClockCommand<Void> {

    public SetColor {
        if (rgbHex == null || !DisplayText.isSupported(rgbHex)) {
            throw new IllegalArgumentException("Unsupported color: " + rgbHex);
        }
    }

    @Override
    public String path() {
        return "/api/lights/" + rgbHex;
    }

    @Override
    public RateLimit rateLimit() {
        return RateLimit.LIGHTS;
    }
}
