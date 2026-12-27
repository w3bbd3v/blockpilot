package com.blockpilot.server.admin;

import com.blockpilot.server.blockclock.BlockClockClient;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class AdminControllerTest {

    private final BlockClockClient blockClockClient = mock(BlockClockClient.class);
    private final AdminController controller = new AdminController(blockClockClient);

    @Test
    void reboot_delegatesToClient() {
        controller.reboot();

        verify(blockClockClient).reboot();
    }

    @Test
    void pauseUpdates_delegatesToClient() {
        controller.pauseUpdates();

        verify(blockClockClient).pauseUpdates();
    }
}
