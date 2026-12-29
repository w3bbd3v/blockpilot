package com.blockpilot.server.admin;

import com.blockpilot.server.blockclock.BlockClockClient;
import com.blockpilot.server.blockclock.InvalidUpdateRateException;
import com.blockpilot.server.blockclock.PauseUpdates;
import com.blockpilot.server.blockclock.PowerDown;
import com.blockpilot.server.blockclock.Reboot;
import com.blockpilot.server.blockclock.ResumeUpdates;
import com.blockpilot.server.blockclock.SetUpdateRate;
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

        verify(blockClockClient).execute(new Reboot());
    }

    @Test
    void pauseUpdates_delegatesToClient() {
        controller.pauseUpdates();

        verify(blockClockClient).execute(new PauseUpdates());
    }

    @Test
    void resumeUpdates_delegatesToClient() {
        controller.resumeUpdates();

        verify(blockClockClient).execute(new ResumeUpdates());
    }

    @Test
    void setUpdateRate_delegatesWithTheRate() {
        controller.setUpdateRate(new UpdateRateRequest(15));

        verify(blockClockClient).execute(new SetUpdateRate(new UpdateRate(15)));
    }

    @Test
    void setUpdateRate_rejectsARateOutsideFiveToSixtyMinutes() {
        assertThatThrownBy(() -> controller.setUpdateRate(new UpdateRateRequest(1)))
            .isInstanceOf(InvalidUpdateRateException.class);
        assertThatThrownBy(() -> controller.setUpdateRate(new UpdateRateRequest(null)))
            .isInstanceOf(InvalidUpdateRateException.class);

        verifyNoInteractions(blockClockClient);
    }

    @Test
    void powerDown_delegatesToClient() {
        controller.powerDown();

        verify(blockClockClient).execute(new PowerDown());
    }
}
