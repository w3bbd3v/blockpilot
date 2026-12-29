package com.blockpilot.server.firmware;

/**
 * The firmware on the BlockClock against the newest one Coinkite has published.
 *
 * @param installed       what the BlockClock reports, or null if it didn't say
 * @param latest          the newest published version, e.g. "1.2.3"
 * @param released        when the newest version was published, e.g. "2024-12-11"
 * @param updateAvailable the published version is newer than the installed one
 * @param changeLogUrl    where to read what changed
 */
public record FirmwareCheck(String installed, String latest, String released, boolean updateAvailable,
                            String changeLogUrl) {}
