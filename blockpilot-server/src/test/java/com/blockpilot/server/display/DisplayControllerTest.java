package com.blockpilot.server.display;

import com.blockpilot.server.blockclock.BlockClockClient;
import com.blockpilot.server.blockclock.DisplayText;
import com.blockpilot.server.blockclock.FlashResult;
import com.blockpilot.server.blockclock.InvalidDisplayTextException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class DisplayControllerTest {

    private BlockClockClient blockClockClient;
    private DisplayController controller;

    @BeforeEach
    void setUp() {
        blockClockClient = mock(BlockClockClient.class);
        controller = new DisplayController(blockClockClient);
    }

    @Test
    void setColor_delegatesToClientWithHexColor() {
        controller.setColor(new ColorRequest("FF0000"));

        verify(blockClockClient).setColor("FF0000");
    }

    @Test
    void showText_delegatesToClientWithText() {
        controller.showText(new TextRequest("HODL"));

        verify(blockClockClient).showText(new DisplayText("HODL"));
    }

    @Test
    void showText_allowsSpaces() {
        controller.showText(new TextRequest("A pear"));

        verify(blockClockClient).showText(new DisplayText("A pear"));
    }

    @Test
    void showText_rejectsBlankText() {
        assertThatThrownBy(() -> controller.showText(new TextRequest("  ")))
            .isInstanceOf(InvalidDisplayTextException.class);

        verifyNoInteractions(blockClockClient);
    }

    @Test
    void showText_rejectsCharactersTheBlockClockCannotReceive() {
        assertThatThrownBy(() -> controller.showText(new TextRequest("A/B")))
            .isInstanceOf(InvalidDisplayTextException.class);

        verifyNoInteractions(blockClockClient);
    }

    @Test
    void showText_rejectsMissingText() {
        assertThatThrownBy(() -> controller.showText(new TextRequest(null)))
            .isInstanceOf(InvalidDisplayTextException.class);

        verifyNoInteractions(blockClockClient);
    }

    @Test
    void showText_rejectsTextLongerThanTheDisplay() {
        assertThatThrownBy(() -> controller.showText(new TextRequest("HODL HODL")))
            .isInstanceOf(InvalidDisplayTextException.class)
            .hasMessage("Text must fit the BlockClock's 7 cells");

        verifyNoInteractions(blockClockClient);
    }

    @Test
    void flashLights_reportsThatTheLightsFlashed() {
        when(blockClockClient.flashLights()).thenReturn(FlashResult.FLASHED);

        assertThat(controller.flashLights()).isEqualTo(new FlashResponse(true));
    }

    @Test
    void flashLights_reportsWhenFlashingIsTurnedOffOnTheBlockClock() {
        when(blockClockClient.flashLights()).thenReturn(FlashResult.DISABLED);

        assertThat(controller.flashLights()).isEqualTo(new FlashResponse(false));
    }
}
