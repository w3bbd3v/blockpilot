package com.blockpilot.server.firmware;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class FirmwareControllerTest {

    @Test
    void check_returnsTheCheckersResult() {
        FirmwareChecker checker = mock(FirmwareChecker.class);
        var result = new FirmwareCheck("1.2.3", "1.2.3", "2024-12-11", false, "https://blockclockmini.com/firmware/ChangeLog.html");
        when(checker.check()).thenReturn(result);

        assertThat(new FirmwareController(checker).check()).isEqualTo(result);
    }
}
