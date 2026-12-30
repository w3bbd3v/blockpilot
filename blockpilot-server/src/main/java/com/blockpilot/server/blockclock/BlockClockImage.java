package com.blockpilot.server.blockclock;

import java.util.Arrays;
import java.util.stream.Collectors;

/**
 * The images built into the BlockClock firmware, by the name its API uses. {@code comma} and
 * {@code dot} work on firmware 1.2.3 but aren't in the API docs.
 */
public enum BlockClockImage {
    BITCOIN("bitcoin", "Bitcoin"),
    LITECOIN("litecoin", "Litecoin"),
    BAR("bar", "Bar (divider)"),
    OD_WORDMARK("od_wordmark", "Opendime wordmark"),
    REGISTER("register", "Register"),
    HONEY("honey", "Honey badger"),
    YELLOW_STARS("yellow_stars", "Yellow stars"),
    YELLOW_1("yellow_1", "Yellow 1"),
    COMMA("comma", "Comma"),
    DOT("dot", "Dot");

    private final String apiName;
    private final String label;

    BlockClockImage(String apiName, String label) {
        this.apiName = apiName;
        this.label = label;
    }

    public String apiName() {
        return apiName;
    }

    /** What to call the image in the UI, such as "Honey badger" for {@code honey}. */
    public String label() {
        return label;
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
