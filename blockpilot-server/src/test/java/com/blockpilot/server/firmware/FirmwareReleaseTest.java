package com.blockpilot.server.firmware;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class FirmwareReleaseTest {

    static final String SIGNATURES = """
        -----BEGIN PGP SIGNED MESSAGE-----
        Hash: SHA256

        cfdba114e3fd83d3e43088258c5c5159f70f9ca6ddcd5bfe0dbfd9f6ffdcec47  ChangeLog.md
        052745f5d7c3c24d5c672a73e531b10583433fa6bd985c0bf4e998a0dee8ce70  2024-12-11T1705-v1.2.3-bc-mini.bin
        04421c3e232c63cff72811d8e296ee685d5e514e050e3815c697656e559da515  2022-10-03T2015-v1.2.2-bc-mini.bin
        c732af2f22f678f1403e606ed739b628431fcc18f63c30660328e012b4ecb084  2022-10-03T1820-v1.2.1-bc-mini.bin
        ae06128af7de77a3c0197d34d3a4163e629b13b1af4290ce1327dc1371d0a782  2022-08-26T1525-v1.2.0-bc-mini.bin
        021866773dcd167b1aeeab91351f3282c34eb090322c374138f6576cacf30bd0  2021-10-18T1705-v1.1.1-bc-mini.bin
        """;

    @Test
    void findsTheNewestMiniRelease() {
        assertThat(FirmwareRelease.latestMini(SIGNATURES))
            .contains(new FirmwareRelease(new FirmwareVersion(1, 2, 3), LocalDate.of(2024, 12, 11)));
    }

    @Test
    void goesByVersionWhateverTheOrder() {
        String text = "2021-10-18T1705-v1.1.1-bc-mini.bin\n2025-01-02T0900-v1.2.10-bc-mini.bin\n2024-12-11T1705-v1.2.9-bc-mini.bin";

        assertThat(FirmwareRelease.latestMini(text).orElseThrow().version()).isEqualTo(new FirmwareVersion(1, 2, 10));
    }

    @Test
    void ignoresFilesForOtherModels() {
        String text = "2026-01-01T0000-v9.9.9-bc-micro.bin\n2024-12-11T1705-v1.2.3-bc-mini.bin";

        assertThat(FirmwareRelease.latestMini(text).orElseThrow().version()).isEqualTo(new FirmwareVersion(1, 2, 3));
    }

    @Test
    void findsNothingWithoutMiniFiles() {
        assertThat(FirmwareRelease.latestMini("ChangeLog.md")).isEmpty();
    }
}
