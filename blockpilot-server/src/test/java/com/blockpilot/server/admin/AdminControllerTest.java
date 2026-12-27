package com.blockpilot.server.admin;

import com.blockpilot.server.blockclock.BlockClockClient;
import com.blockpilot.server.blockclock.InvalidUpdateRateException;
import com.blockpilot.server.blockclock.UpdateRate;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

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

    @Test
    void resumeUpdates_delegatesWithTheRate() {
        controller.resumeUpdates(new ResumeRequest(15));

        verify(blockClockClient).resumeUpdates(new UpdateRate(15));
    }

    @Test
    void resumeUpdates_rejectsARateOutsideFiveToSixtyMinutes() {
        assertThatThrownBy(() -> controller.resumeUpdates(new ResumeRequest(1)))
            .isInstanceOf(InvalidUpdateRateException.class);
        assertThatThrownBy(() -> controller.resumeUpdates(new ResumeRequest(null)))
            .isInstanceOf(InvalidUpdateRateException.class);

        verifyNoInteractions(blockClockClient);
    }
}
