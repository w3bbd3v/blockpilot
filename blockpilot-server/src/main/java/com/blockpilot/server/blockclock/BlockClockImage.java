package com.blockpilot.server.blockclock;

import java.util.Arrays;
import java.util.stream.Collectors;

/** The images built into the BlockClock firmware, by the name its API uses. */
public enum BlockClockImage {
    BITCOIN("bitcoin"),
    LITECOIN("litecoin"),
    BAR("bar"),
    OD_WORDMARK("od_wordmark"),
    REGISTER("register"),
    HONEY("honey"),
    YELLOW_STARS("yellow_stars"),
    YELLOW_1("yellow_1");

    private final String apiName;

    BlockClockImage(String apiName) {
        this.apiName = apiName;
    }

    public String apiName() {
        return apiName;
    }

    public static BlockClockImage fromApiName(String name) {
        return Arrays.stream(values())
            .filter(image -> image.apiName.equals(name))
            .findFirst()
            .orElseThrow(() -> new InvalidImageException("Image must be one of " + Arrays.stream(values())
                .map(BlockClockImage::apiName)
                .collect(Collectors.joining(", "))));
    }
}
