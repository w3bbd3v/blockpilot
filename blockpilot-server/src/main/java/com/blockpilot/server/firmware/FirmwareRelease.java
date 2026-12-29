package com.blockpilot.server.firmware;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * One published BlockClock mini firmware file. Coinkite names them
 * {@code YYYY-MM-DDTHHMM-vX.Y.Z-bc-mini.bin}, e.g. {@code 2024-12-11T1705-v1.2.3-bc-mini.bin}.
 */
record FirmwareRelease(FirmwareVersion version, LocalDate released) {

    private static final Pattern MINI_FILE =
        Pattern.compile("(\\d{4}-\\d{2}-\\d{2}T\\d{4})-v(\\d+\\.\\d+\\.\\d+)-bc-mini\\.bin");
    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HHmm");

    /** The newest mini release named anywhere in {@code text}, such as Coinkite's signatures.txt. */
    static Optional<FirmwareRelease> latestMini(String text) {
        Matcher m = MINI_FILE.matcher(text);
        FirmwareRelease latest = null;
        while (m.find()) {
            var release = new FirmwareRelease(
                FirmwareVersion.parse(m.group(2)).orElseThrow(),
                LocalDateTime.parse(m.group(1), STAMP).toLocalDate());
            if (latest == null || NEWEST_FIRST.compare(release, latest) < 0) {
                latest = release;
            }
        }
        return Optional.ofNullable(latest);
    }

    private static final Comparator<FirmwareRelease> NEWEST_FIRST =
        Comparator.comparing(FirmwareRelease::version).thenComparing(FirmwareRelease::released).reversed();
}
